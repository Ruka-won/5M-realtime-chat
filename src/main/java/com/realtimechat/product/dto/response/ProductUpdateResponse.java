package com.realtimechat.product.dto.response;

import lombok.Getter;

@Getter
public class ProductUpdateResponse {

	private final Long productId;

	public ProductUpdateResponse(Long productId) {
		this.productId = productId;
	}
}
