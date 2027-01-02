package com.realtimechat.cart.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

/** 장바구니 수량 변경 요청이다. */
@Getter
public class CartItemUpdateRequest {

	@NotNull(message = "수량은 필수입니다.")
	@Min(value = 1, message = "수량은 1개 이상이어야 합니다.")
	private final Integer quantity;

	public CartItemUpdateRequest(Integer quantity) {
		this.quantity = quantity;
	}
}
