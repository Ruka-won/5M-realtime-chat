package com.realtimechat.product.dto.response;

import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import lombok.Getter;

@Getter
public class ProductListResponse {

	private Long id;

	private String name;

	private Integer price;

	private Integer stock;

	private String imageUrl;

	private ProductStatus status;

	private SaleType saleType;

	public ProductListResponse(Long id, String name, Integer price, Integer stock, String imageUrl,
		ProductStatus status, SaleType saleType) {
		this.id = id;
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.imageUrl = imageUrl;
		this.status = status;
		this.saleType = saleType;
	}
}