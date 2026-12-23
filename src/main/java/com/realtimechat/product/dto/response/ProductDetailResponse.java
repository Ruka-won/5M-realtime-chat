package com.realtimechat.product.dto.response;

import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import lombok.Getter;

@Getter
public class ProductDetailResponse {

	private Long id;

	private String name;

	private Integer price;

	private Integer stock;

	private String description;

	private String imageUrl;

	private ProductStatus status;

	private SaleType saleType;

	public ProductDetailResponse(Long id, String name, Integer price, Integer stock, String description,
		String imageUrl,
		ProductStatus status, SaleType saleType) {
		this.id = id;
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.description = description;
		this.imageUrl = imageUrl;
		this.status = status;
		this.saleType = saleType;
	}
}

