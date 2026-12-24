package com.realtimechat.payment.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RefundRequest(
	@Positive Long amount,
	@Size(max = 255) String reason
) {
}