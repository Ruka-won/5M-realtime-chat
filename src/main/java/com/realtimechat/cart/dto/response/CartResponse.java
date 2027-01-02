package com.realtimechat.cart.dto.response;

import com.realtimechat.common.response.PageResponse;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 장바구니 조회 응답이다. */
@Getter
@RequiredArgsConstructor
public class CartResponse {

	private final Long cartId;
	private final PageResponse<CartItemResponse> items;
}
