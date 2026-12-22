package com.realtimechat.product.dto.response;

import lombok.Getter;

@Getter
public class ProductCreateResponse {

	private final Long id;

	public ProductCreateResponse(Long id){
		this.id = id;
	}
}
