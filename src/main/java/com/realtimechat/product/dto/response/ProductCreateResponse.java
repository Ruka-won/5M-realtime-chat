package com.realtimechat.product.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 상품 등록 응답이다. */
@Getter
@RequiredArgsConstructor
public class ProductCreateResponse {

	private final Long id;
	private final String name;
	private final Integer price;
}