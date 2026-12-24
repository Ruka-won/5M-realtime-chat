package com.realtimechat.product.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ProductCreateResponse {

	private final Long id;

	private final String name;

	private final Integer price;

}
