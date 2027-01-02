package com.realtimechat.order.entity;

import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.product.entity.Product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 주문 항목 엔티티이다. */
@Getter
@Entity
@Table(name = "order_items")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id")
	private Order order;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id")
	private Product product;

	@Column(nullable = false, length = 100)
	private String productName;

	@Column(nullable = false)
	private Integer unitPrice;

	@Column(nullable = false)
	private Integer quantity;

	@Builder
	private OrderItem(Order order, Product product, String productName, Integer unitPrice, Integer quantity) {
		this.order = order;
		this.product = product;
		this.productName = productName;
		this.unitPrice = unitPrice;
		this.quantity = quantity;
	}
}