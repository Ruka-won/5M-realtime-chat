package com.realtimechat.cart.entity;

import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.product.entity.Product;
import com.realtimechat.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 장바구니 항목 엔티티이다. */
@Getter
@Entity
@Table(
	name = "cart_items",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_cart_items_cart_product", columnNames = {"cart_id", "product_id"})
	}
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CartItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cart_id")
	private Cart cart;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id")
	private Product product;

	@Column(nullable = false)
	private Integer quantity;

	@Builder
	private CartItem(Cart cart, User user, Product product, Integer quantity) {
		this.cart = cart;
		this.user = user;
		this.product = product;
		this.quantity = quantity;
	}

	/**
	 * 수량을 더한다.
	 *
	 * @param quantity 더할 수량
	 */
	public void addQuantity(Integer quantity) {
		this.quantity += quantity;
	}

	/**
	 * 수량을 바꾼다.
	 *
	 * @param quantity 바꿀 수량
	 */
	public void updateQuantity(Integer quantity) {
		this.quantity = quantity;
	}
}
