package com.realtimechat.order.service;

import java.util.Objects;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.order.entity.Order;
import com.realtimechat.order.repository.OrderRepository;
import com.realtimechat.payment.client.PortOneClient;
import com.realtimechat.payment.entity.Payment;
import com.realtimechat.payment.entity.Refund;
import com.realtimechat.payment.enums.PaymentStatus;
import com.realtimechat.payment.repository.PaymentRepository;
import com.realtimechat.payment.repository.RefundRepository;

@Service
public class OrderPaymentService {

	private final OrderRepository orderRepository;
	private final PaymentRepository paymentRepository;
	private final RefundRepository refundRepository;
	private final PortOneClient portOneClient;

	public OrderPaymentService(
		OrderRepository orderRepository,
		PaymentRepository paymentRepository,
		RefundRepository refundRepository,
		PortOneClient portOneClient
	) {
		this.orderRepository = orderRepository;
		this.paymentRepository = paymentRepository;
		this.refundRepository = refundRepository;
		this.portOneClient = portOneClient;
	}

	@Transactional
	public ConfirmResult confirmPayment(Long userId, Long orderId, String paymentId) {
		// 락 순서 통일: Order -> Payment
		Order order = orderRepository.findByIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("주문이 없습니다. orderId=" + orderId));

		// 주문한 사람이 본인인지 확인
		if(!order.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
		}

		Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("결제 정보가 없습니다. orderId=" + orderId));

		// 상태 역전 방지
		if (payment.getStatus() == PaymentStatus.CANCELLED) {
			throw new IllegalStateException("취소/환불된 결제는 확인할 수 없습니다. orderId=" + orderId);
		}

		// 동일 paymentId 재요청은 멱등 반환, 다른 paymentId는 충돌 차단
		if (payment.getStatus() == PaymentStatus.PAID) {
			if (Objects.equals(payment.getPaymentId(), paymentId)) {
				return new ConfirmResult(
					order.getId(),
					payment.getPaymentId(),
					payment.getStatus().name(),
					"이미 결제가 확인되었습니다."
				);
			}
			throw new IllegalStateException(
				"이미 다른 결제로 완료된 주문입니다. orderId=" + orderId
			);
		}

		var paymentInfo = portOneClient.getPayment(paymentId);

		if (!"PAID".equalsIgnoreCase(paymentInfo.status())) {
			throw new IllegalStateException("결제 완료 상태가 아닙니다. status=" + paymentInfo.status());
		}

		Integer paidAmount = toIntegerAmount(paymentInfo.amount());
		Integer orderAmount = toIntegerAmount(order.getTotalAmount());
		if (!Objects.equals(orderAmount, paidAmount)) {
			throw new IllegalArgumentException(
				"결제 금액이 주문 금액과 일치하지 않습니다. orderId=" + orderId
			);
		}

		payment.markPaid(paymentId, paidAmount);
		order.markPaid();

		return new ConfirmResult(
			order.getId(),
			payment.getPaymentId(),
			payment.getStatus().name(),
			"결제가 확인되었습니다."
		);
	}

	@Transactional
	public RefundResult refundPayment(Long userId, Long orderId, String reason) {
		// 락 순서 통일: Order -> Payment
		Order order = orderRepository.findByIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("주문이 없습니다. orderId=" + orderId));

		// 주문한 사람이 본인인지 확인
		if (!order.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
		}

		Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("결제 정보가 없습니다. orderId=" + orderId));

		// 이미 환불 이력이 있으면 멱등/중복 방지
		if (refundRepository.existsByOrder_Id(orderId) || payment.getStatus() == PaymentStatus.CANCELLED) {
			return new RefundResult(
				order.getId(),
				payment.getPaymentId(),
				payment.getStatus().name(),
				"이미 환불 처리된 주문입니다."
			);
		}

		if (payment.getStatus() != PaymentStatus.PAID) {
			throw new IllegalStateException("결제 완료 상태만 환불할 수 있습니다. status=" + payment.getStatus());
		}

		String safeReason = (reason == null || reason.isBlank()) ? "고객 환불 요청" : reason;

		// 1. 포트원 취소 호출
		portOneClient.cancelPayment(payment.getPaymentId(), safeReason);

		// 2. 결제/주문 상태 전환
		payment.markCancelled();
		order.markRefunded();

		// 3. 환불 이력 저장 (refunds.order_id unique 제약 대비)
		Refund refund = Refund.builder()
			.order(order)
			.reason(safeReason)
			.build();

		try {
			refundRepository.saveAndFlush(refund);
		} catch (DataIntegrityViolationException e) {
			throw new IllegalStateException("이미 환불 처리된 주문입니다. orderId=" + orderId, e);
		}

		return new RefundResult(
			order.getId(),
			payment.getPaymentId(),
			payment.getStatus().name(),
			"환불이 완료되었습니다."
		);
	}

	private Integer toIntegerAmount(Object amount) {
		if (amount instanceof Integer i) {
			return i;
		}
		if (amount instanceof Long l) {
			return Math.toIntExact(l);
		}
		if (amount instanceof Number n) {
			return n.intValue();
		}
		throw new IllegalStateException("지원하지 않는 금액 타입입니다: " + amount);
	}

	public record ConfirmResult(Long orderId, String paymentId, String status, String message) {}

	public record RefundResult(Long orderId, String paymentId, String status, String message) {}
}