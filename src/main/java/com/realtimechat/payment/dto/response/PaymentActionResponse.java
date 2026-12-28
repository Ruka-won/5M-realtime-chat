package com.realtimechat.payment.dto.response;

import com.realtimechat.payment.enums.PaymentStatus;

public record PaymentActionResponse(
	Long orderId,
	String paymentId,
	PaymentStatus status,
	String message
) {
	public static PaymentActionResponse of(Long orderId, String paymentId, PaymentStatus status, String message) {
		return new PaymentActionResponse(orderId, paymentId, status, message);
	}
}