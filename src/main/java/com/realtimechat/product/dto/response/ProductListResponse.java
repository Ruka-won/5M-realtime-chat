package com.realtimechat.product.dto.response;

import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 상품 목록 응답이다. */
@Getter
@RequiredArgsConstructor
public class ProductListResponse {

	private final Long id;
	private final String name;
	private final Integer price;
	private final Integer stock;
	private final String imageUrl;
	private final ProductStatus status;
	private final SaleType saleType;
}