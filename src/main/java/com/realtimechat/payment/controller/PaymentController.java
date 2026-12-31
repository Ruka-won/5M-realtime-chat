package com.realtimechat.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.order.service.OrderPaymentService;
import com.realtimechat.payment.dto.request.PaymentConfirmRequest;
import com.realtimechat.payment.dto.request.RefundRequest;

@RestController
public class PaymentController {

	private final OrderPaymentService orderPaymentService;

	public PaymentController(OrderPaymentService orderPaymentService) {
		this.orderPaymentService = orderPaymentService;
	}

	@PostMapping("/payments/confirm")
	public ResponseEntity<OrderPaymentService.ConfirmResult> confirmPayment(
		@AuthenticationPrincipal Long userId,
		Long orderId,
		@RequestBody PaymentConfirmRequest request
	) {
		Long resolvedOrderId = (orderId != null) ? orderId : request.orderId();
		String paymentId = request.paymentId();

		return ResponseEntity.ok(
			orderPaymentService.confirmPayment(userId, resolvedOrderId, paymentId)
		);
	}

	@PostMapping("/orders/{orderId}/refunds")
	public ResponseEntity<OrderPaymentService.RefundResult> refundPayment(
		@AuthenticationPrincipal Long userId,
		@PathVariable Long orderId,
		@RequestBody(required = false) RefundRequest request
	) {
		String reason = (request == null) ? null : request.reason();
		return ResponseEntity.ok(
			orderPaymentService.refundPayment(userId, orderId, reason)
		);
	}
}