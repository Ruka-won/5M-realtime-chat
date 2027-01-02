package com.realtimechat.product.entity;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 상품 엔티티이다. */
@Getter
@Entity
@Table(
	name = "products",
	indexes = {
		@Index(name = "idx_products_status_stock", columnList = "status, deleted_at, stock, sale_type"),
		@Index(name = "idx_products_status_created_at", columnList = "status, deleted_at, created_at, sale_type")
	}
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "admin_id")
	private Admin admin;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false)
	private Integer price;

	@Column(nullable = false)
	private Integer stock;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;

	@Column(length = 500)
	private String imageUrl;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, columnDefinition = "varchar(20)")
	private ProductStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private SaleType saleType;

	@Builder
	private Product(
		Admin admin,
		String name,
		Integer price,
		Integer stock,
		String description,
		String imageUrl,
		ProductStatus status,
		SaleType saleType
	) {
		this.admin = admin;
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.description = description;
		this.imageUrl = imageUrl;
		this.status = status;
		this.saleType = saleType;
	}

	/**
	 * 상품 정보를 수정한다.
	 *
	 * @param name 상품명
	 * @param price 가격
	 * @param stock 재고
	 * @param description 설명
	 * @param imageUrl 이미지 URL
	 * @param status 상품 상태
	 * @param saleType 판매 유형
	 */
	public void update(
		String name,
		Integer price,
		Integer stock,
		String description,
		String imageUrl,
		ProductStatus status,
		SaleType saleType
	) {
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.description = description;
		this.imageUrl = imageUrl;
		this.status = status;
		this.saleType = saleType;
	}

	/**
	 * 재고를 차감한다.
	 *
	 * @param quantity 차감할 수량
	 */
	public void decreaseStock(Integer quantity) {
		this.stock -= quantity;

		// 재고 0이면 품절
		if (this.stock == 0) {
			this.status = ProductStatus.SOLDOUT;
		}
	}
}