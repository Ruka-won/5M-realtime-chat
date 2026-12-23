package com.realtimechat.cart.dto.response;

import lombok.Getter;

@Getter
public class CartItemCreateResponse {

	private final Long cartItemId;

	private final Integer quantity;

	public CartItemCreateResponse(Long cartItemId, Integer quantity) {
		this.cartItemId = cartItemId;
		this.quantity = quantity;
	}
}
