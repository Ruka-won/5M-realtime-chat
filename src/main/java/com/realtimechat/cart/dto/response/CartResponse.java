package com.realtimechat.cart.dto.response;

import com.realtimechat.common.response.PageResponse;

import lombok.Getter;

@Getter
public class CartResponse {

	private Long cartId;
	private PageResponse<CartItemResponse> items;

	public CartResponse(Long cartId, PageResponse<CartItemResponse> items) {
		this.cartId = cartId;
		this.items = items;
	}
}