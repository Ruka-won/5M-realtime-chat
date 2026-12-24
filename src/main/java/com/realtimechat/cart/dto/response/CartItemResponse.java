package com.realtimechat.cart.dto.response;

import com.realtimechat.product.enums.ProductStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CartItemResponse {

	private Long cartItemId;
	private Long productId;
	private String name;
	private Integer price;
	private Integer quantity;
	private ProductStatus status;
}
