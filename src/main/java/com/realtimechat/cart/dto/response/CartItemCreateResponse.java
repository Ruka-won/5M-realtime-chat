package com.realtimechat.cart.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CartItemCreateResponse {

	private final Long cartItemId;

	private final Integer quantity;
}
