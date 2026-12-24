package com.realtimechat.cart.dto.response;

import com.realtimechat.product.enums.ProductStatus;

import lombok.Getter;

@Getter
public class CartItemResponse {

	private Long cartItemId;
	private Long productId;
	private String name;
	private Integer price;
	private Integer quantity;
	private ProductStatus status;

	public CartItemResponse(
		Long cartItemId,
		Long productId,
		String name,
		Integer price,
		Integer quantity,
		ProductStatus status
	) {
		this.cartItemId = cartItemId;
		this.productId = productId;
		this.name = name;
		this.price = price;
		this.quantity = quantity;
		this.status = status;
	}
}
