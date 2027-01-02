package com.realtimechat.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

/** 주문 생성 요청이다. */
@Getter
public class OrderCreateRequest {

	@NotBlank(message = "배송지는 필수입니다.")
	@Size(max = 255, message = "배송지는 255자 이하여야 합니다")
	private final String shippingAddress;

	public OrderCreateRequest(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}
}