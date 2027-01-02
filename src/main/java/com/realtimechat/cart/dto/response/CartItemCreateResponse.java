package com.realtimechat.cart.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 장바구니 담기 응답이다. */
@Getter
@RequiredArgsConstructor
public class CartItemCreateResponse {

	private final Long cartItemId;
	private final Integer quantity;
}
