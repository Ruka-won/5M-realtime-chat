package com.realtimechat.product.dto.response;

import lombok.Getter;

@Getter
public class ProductCreateResponse {

	private final Long id;

	private final String name;

	private final Integer price;

	public ProductCreateResponse(Long id, String name, Integer price){
		this.id = id;
		this.name = name;
		this.price =price;
	}
}
