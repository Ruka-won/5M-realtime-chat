package com.realtimechat.cart.dto.response;

import com.realtimechat.common.response.PageResponse;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CartResponse {

	private Long cartId;
	private PageResponse<CartItemResponse> items;

}