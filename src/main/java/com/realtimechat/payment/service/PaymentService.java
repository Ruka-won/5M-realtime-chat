package com.realtimechat.payment.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.order.entity.Order;
import com.realtimechat.order.enums.OrderStatus;
import com.realtimechat.order.repository.OrderRepository;
import com.realtimechat.payment.client.PortOneClient;
import com.realtimechat.payment.client.PortOneWebhookVerifier;
import com.realtimechat.payment.dto.request.PaymentConfirmRequest;
import com.realtimechat.payment.dto.request.RefundRequest;
import com.realtimechat.payment.dto.response.PaymentActionResponse;
import com.realtimechat.payment.entity.Payment;
import com.realtimechat.payment.entity.PaymentWebhookLog;
import com.realtimechat.payment.enums.PaymentStatus;
import com.realtimechat.payment.repository.PaymentRepository;
import com.realtimechat.payment.repository.PaymentWebhookLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

	private final OrderRepository orderRepository;
	private final PaymentRepository paymentRepository;
	private final PaymentWebhookLogRepository webhookLogRepository;
	private final PortOneClient portOneClient;
	private final PortOneWebhookVerifier webhookVerifier;

	@Transactional
	public PaymentActionResponse confirmPayment(Long userId, PaymentConfirmRequest request) {
		Order order = loadOwnedOrder(userId, request.orderId());
		Payment payment = paymentRepository.findByOrderId(order.getId())
			.orElseGet(() -> createReadyPayment(order, request.paymentId()));

		if (isAlreadyConfirmed(order, payment, request.paymentId())) {
			return PaymentActionResponse.of(order.getId(), payment.getPaymentId(), PaymentStatus.PAID, "이미 확인된 결제입니다.");
		}

		validatePendingAndAmount(order, request.amount().intValue());

		PortOneClient.PortOnePaymentInfo pgInfo = portOneClient.getPayment(request.paymentId());
		if (!"PAID".equalsIgnoreCase(pgInfo.status()) || !order.getTotalAmount().equals(pgInfo.amount())) {
			throw new IllegalStateException("PG 결제 검증에 실패했습니다.");
		}

		payment.markPaid(request.paymentId(), pgInfo.amount());
		paymentRepository.save(payment);
		order.markPaid();

		return PaymentActionResponse.of(order.getId(), payment.getPaymentId(), PaymentStatus.PAID, "결제가 확인되었습니다.");
	}

	@Transactional
	public void handleWebhook(String webhookId, String timestamp, String signature, String rawBody) {
		webhookVerifier.verify(webhookId, timestamp, signature, rawBody);

		if (webhookLogRepository.existsByWebhookId(webhookId)) {
			log.debug("duplicate webhook skipped: {}", webhookId);
			return;
		}

		String paymentId = portOneClient.extractPaymentId(rawBody);
		PortOneClient.PortOnePaymentInfo pgInfo = portOneClient.getPayment(paymentId);

		paymentRepository.findByPaymentId(paymentId).ifPresent(payment -> syncFromPg(payment, paymentId, pgInfo));
		webhookLogRepository.save(new PaymentWebhookLog(webhookId));
	}

	@Transactional
	public PaymentActionResponse cancelPendingOrder(Long userId, Long orderId) {
		Order order = loadOwnedOrder(userId, orderId);
		if (order.getStatus() == OrderStatus.PAID) {
			throw new IllegalStateException("결제 완료 주문은 환불 API를 사용해야 합니다.");
		}

		String paymentId = paymentRepository.findByOrderId(order.getId())
			.map(payment -> {
				if (payment.getStatus() == PaymentStatus.PAID) {
					throw new IllegalStateException("결제 완료 내역이 있어 취소할 수 없습니다.");
				}
				payment.markCancelled();
				return payment.getPaymentId();
			})
			.orElse(null);

		order.cancelPending();
		return PaymentActionResponse.of(order.getId(), paymentId, PaymentStatus.CANCELLED, "결제 대기 주문이 취소되었습니다.");
	}

	@Transactional
	public PaymentActionResponse requestRefund(Long userId, Long orderId, RefundRequest request) {
		Order order = loadOwnedOrder(userId, orderId);
		Payment payment = paymentRepository.findByOrderId(order.getId())
			.orElseThrow(() -> new IllegalStateException("결제 내역이 없습니다."));

		if (order.getStatus() == OrderStatus.REFUNDED) {
			return PaymentActionResponse.of(order.getId(), payment.getPaymentId(), PaymentStatus.CANCELLED, "이미 환불된 주문입니다.");
		}
		if (order.getStatus() != OrderStatus.PAID || payment.getStatus() != PaymentStatus.PAID) {
			throw new IllegalStateException("결제 완료 상태만 환불할 수 있습니다.");
		}

		String reason = resolveReason(request);
		portOneClient.cancelPayment(payment.getPaymentId(), reason);

		payment.markCancelled();
		order.markRefunded();

		return PaymentActionResponse.of(order.getId(), payment.getPaymentId(), PaymentStatus.CANCELLED, "환불이 처리되었습니다.");
	}

	private Order loadOwnedOrder(Long userId, Long orderId) {
		Order order = orderRepository.findById(orderId)
			.orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다: " + orderId));
		if (userId != null && !order.isOwnedBy(userId)) {
			throw new SecurityException("주문 접근 권한이 없습니다.");
		}
		return order;
	}

	private Payment createReadyPayment(Order order, String paymentId) {
		return Payment.builder()
			.order(order)
			.paymentId(paymentId)
			.amount(order.getTotalAmount())
			.status(PaymentStatus.READY)
			.build();
	}

	private boolean isAlreadyConfirmed(Order order, Payment payment, String paymentId) {
		return order.getStatus() == OrderStatus.PAID
			&& payment.getStatus() == PaymentStatus.PAID
			&& paymentId.equals(payment.getPaymentId());
	}

	private void validatePendingAndAmount(Order order, int requestAmount) {
		if (order.getStatus() != OrderStatus.PENDING) {
			throw new IllegalStateException("결제 대기 상태의 주문만 확인할 수 있습니다.");
		}
		if (order.getTotalAmount() != requestAmount) {
			throw new IllegalArgumentException("결제 금액이 주문 금액과 일치하지 않습니다.");
		}
	}

	private void syncFromPg(Payment payment, String paymentId, PortOneClient.PortOnePaymentInfo pgInfo) {
		Order order = payment.getOrder();
		if ("PAID".equalsIgnoreCase(pgInfo.status())) {
			if (order.getStatus() == OrderStatus.PENDING && order.getTotalAmount().equals(pgInfo.amount())) {
				payment.markPaid(paymentId, pgInfo.amount());
				order.markPaid();
			}
			return;
		}
		if ("CANCELLED".equalsIgnoreCase(pgInfo.status())) {
			payment.markCancelled();
			if (order.getStatus() == OrderStatus.PAID) {
				order.markRefunded();
			} else if (order.getStatus() == OrderStatus.PENDING) {
				order.cancelPending();
			}
		}
	}

	private String resolveReason(RefundRequest request) {
		if (request == null || request.reason() == null || request.reason().isBlank()) {
			return "사용자 환불 요청";
		}
		return request.reason();
	}
}