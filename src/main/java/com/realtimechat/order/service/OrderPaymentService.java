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

/** 주문 결제 확인·환불 서비스이다. */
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

	/**
	 * 결제를 확인한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param orderId 주문 ID
	 * @param paymentId 결제 ID
	 * @return 결제 확인 결과
	 * @throws BusinessException 본인 주문이 아니면 ORDER_NOT_FOUND
	 * @throws IllegalArgumentException 주문·결제가 없거나 금액이 다르면
	 * @throws IllegalStateException 취소·환불됐거나 이미 완료됐거나 결제 완료 상태가 아니면
	 */
	@Transactional
	public ConfirmResult confirmPayment(Long userId, Long orderId, String paymentId) {
		// 주문 찾기
		Order order = orderRepository.findByIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("주문이 없습니다. orderId=" + orderId));

		// 본인 확인
		if(!order.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
		}

		// 결제 찾기
		Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("결제 정보가 없습니다. orderId=" + orderId));

		// 취소·환불 확인
		if (payment.getStatus() == PaymentStatus.CANCELLED) {
			throw new IllegalStateException("취소/환불된 결제는 확인할 수 없습니다. orderId=" + orderId);
		}

		// 이미 결제됐는지 확인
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

		// 포트원 결제 조회
		var paymentInfo = portOneClient.getPayment(paymentId);

		// 결제 상태 확인
		if (!"PAID".equalsIgnoreCase(paymentInfo.status())) {
			throw new IllegalStateException("결제 완료 상태가 아닙니다. status=" + paymentInfo.status());
		}

		// 금액 확인
		Integer paidAmount = toIntegerAmount(paymentInfo.amount());
		Integer orderAmount = toIntegerAmount(order.getTotalAmount());
		if (!Objects.equals(orderAmount, paidAmount)) {
			throw new IllegalArgumentException(
				"결제 금액이 주문 금액과 일치하지 않습니다. orderId=" + orderId
			);
		}

		// 상태 변경
		payment.markPaid(paymentId, paidAmount);
		order.markPaid();

		// 반환
		return new ConfirmResult(
			order.getId(),
			payment.getPaymentId(),
			payment.getStatus().name(),
			"결제가 확인되었습니다."
		);
	}

	/**
	 * 결제를 환불한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param orderId 주문 ID
	 * @param reason 환불 사유
	 * @return 환불 결과
	 * @throws BusinessException 본인 주문이 아니면 ORDER_NOT_FOUND
	 * @throws IllegalArgumentException 주문·결제가 없으면
	 * @throws IllegalStateException 결제 완료 상태가 아니거나 이미 환불됐으면
	 */
	@Transactional
	public RefundResult refundPayment(Long userId, Long orderId, String reason) {
		// 주문 찾기
		Order order = orderRepository.findByIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("주문이 없습니다. orderId=" + orderId));

		// 본인 확인
		if (!order.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
		}

		// 결제 찾기
		Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
			.orElseThrow(() -> new IllegalArgumentException("결제 정보가 없습니다. orderId=" + orderId));

		// 이미 환불됐는지 확인
		if (refundRepository.existsByOrder_Id(orderId) || payment.getStatus() == PaymentStatus.CANCELLED) {
			return new RefundResult(
				order.getId(),
				payment.getPaymentId(),
				payment.getStatus().name(),
				"이미 환불 처리된 주문입니다."
			);
		}

		// 결제 상태 확인
		if (payment.getStatus() != PaymentStatus.PAID) {
			throw new IllegalStateException("결제 완료 상태만 환불할 수 있습니다. status=" + payment.getStatus());
		}

		String safeReason = (reason == null || reason.isBlank()) ? "고객 환불 요청" : reason;

		// 포트원 취소
		portOneClient.cancelPayment(payment.getPaymentId(), safeReason);

		// 상태 변경
		payment.markCancelled();
		order.markRefunded();

		// 환불 이력 저장
		Refund refund = Refund.builder()
			.order(order)
			.reason(safeReason)
			.build();

		try {
			refundRepository.saveAndFlush(refund);
		} catch (DataIntegrityViolationException e) {
			throw new IllegalStateException("이미 환불 처리된 주문입니다. orderId=" + orderId, e);
		}

		// 반환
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

	/** 결제 확인 결과이다. */
	public record ConfirmResult(Long orderId, String paymentId, String status, String message) {}

	/** 환불 결과이다. */
	public record RefundResult(Long orderId, String paymentId, String status, String message) {}
}