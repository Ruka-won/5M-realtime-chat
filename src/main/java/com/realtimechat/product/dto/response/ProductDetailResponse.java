package com.realtimechat.product.dto.response;

import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ProductDetailResponse {

	private Long id;

	private String name;

	private Integer price;

	private Integer stock;

	private String description;

	private String imageUrl;

	private ProductStatus status;

	private SaleType saleType;

}

