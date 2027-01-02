package com.realtimechat.cart.dto.response;

import com.realtimechat.product.enums.ProductStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 장바구니 항목 응답이다. */
@Getter
@RequiredArgsConstructor
public class CartItemResponse {

	private final Long cartItemId;
	private final Long productId;
	private final String name;
	private final Integer price;
	private final Integer quantity;
	private final ProductStatus status;
}
