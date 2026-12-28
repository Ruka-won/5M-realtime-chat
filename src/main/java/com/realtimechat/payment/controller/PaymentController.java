package com.realtimechat.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.payment.dto.request.PaymentConfirmRequest;
import com.realtimechat.payment.dto.response.PaymentActionResponse;
import com.realtimechat.payment.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

	private final PaymentService paymentService;

	@PostMapping("/confirm")
	public ResponseEntity<PaymentActionResponse> confirmPayment(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody PaymentConfirmRequest request
	) {
		return ResponseEntity.ok(paymentService.confirmPayment(userId, request));
	}

	@PostMapping("/webhook")
	public ResponseEntity<Void> handleWebhook(
		@RequestHeader(value = "webhook-id", required = false) String webhookId,
		@RequestHeader(value = "webhook-timestamp", required = false) String timestamp,
		@RequestHeader(value = "webhook-signature", required = false) String signature,
		@RequestBody String rawBody
	) {
		paymentService.handleWebhook(webhookId, timestamp, signature, rawBody);
		return ResponseEntity.ok().build();
	}
}