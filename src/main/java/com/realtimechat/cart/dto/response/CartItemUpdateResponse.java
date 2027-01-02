package com.realtimechat.cart.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 장바구니 수량 변경 응답이다. */
@Getter
@RequiredArgsConstructor
public class CartItemUpdateResponse {

	private final Long cartItemId;
	private final Integer quantity;
}
