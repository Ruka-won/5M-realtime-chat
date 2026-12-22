package com.realtimechat.product.dto.response;

import java.util.List;

import lombok.Getter;

@Getter
public class ProductListResponse {

	private final List<ProductDetailResponse> productList;

	private Integer page;

	private Integer size;

	private Long totalElements;

	private Integer totalPages;

	public ProductListResponse(
		List<ProductDetailResponse> productList,
		Integer page,
		Integer size,
		Long totalElements,
		Integer totalPages) {
		this.productList = productList;
		this.page = page;
		this.size = size;
		this.totalElements = totalElements;
		this.totalPages = totalPages;
	}
}
