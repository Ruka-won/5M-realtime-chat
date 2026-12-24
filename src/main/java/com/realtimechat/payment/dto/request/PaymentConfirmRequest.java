package com.realtimechat.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentConfirmRequest(
	@NotNull Long orderId,
	@NotBlank String paymentId,
	@NotNull @Positive Long amount
) {}