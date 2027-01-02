package com.realtimechat.product.dto.request;

import org.hibernate.validator.constraints.URL;

import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

/** 상품 등록 요청이다. */
@Getter
public class ProductCreateRequest {

	@NotBlank(message = "상품명은 필수입니다, 상품명 뒤에 무게 단위가 붙어야 합니다.")
	@Size(max = 100, message = "상품명은 100자 이내여야 합니다.")
	private final String name;

	@NotNull(message = "가격은 필수입니다.")
	@Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
	private final Integer price;

	@NotNull(message = "재고 입력은 필수입니다.")
	@Min(value = 0, message = "재고는 0개 이상이어야 합니다.")
	private final Integer stock;

	@NotBlank(message = "상품 설명은 필수입니다.")
	private final String description;

	@URL(message = "올바른 이미지 URL 형식이어야 합니다.")
	@Size(max = 500, message = "이미지 URL은 500자 이내여야 합니다.")
	private final String imageUrl;

	@NotNull(message = "판매 상태는 필수입니다.")
	private final ProductStatus status;

	@NotNull(message = "특가 구분은 필수입니다.")
	private final SaleType saleType;

	public ProductCreateRequest(String name, Integer price, Integer stock, String description, String imageUrl,
		ProductStatus status, SaleType saleType) {
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.description = description;
		this.imageUrl = imageUrl;
		this.status = status;
		this.saleType = saleType;
	}
}