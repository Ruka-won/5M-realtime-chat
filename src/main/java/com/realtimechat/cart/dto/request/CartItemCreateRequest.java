package com.realtimechat.cart.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

/** 장바구니 담기 요청이다. */
@Getter
public class CartItemCreateRequest {

	@NotNull(message = "상품번호는 필수입니다.")
	private final Long productId;

	@NotNull(message = "수량은 필수입니다.")
	@Min(value = 1, message = "수량은 1개 이상이어야 합니다.")
	private final Integer quantity;

	public CartItemCreateRequest(Long productId, Integer quantity) {
		this.productId = productId;
		this.quantity = quantity;
	}
}
