package com.realtimechat.order.entity;

import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.order.enums.OrderStatus;
import com.realtimechat.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

@Getter
@Entity
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "order_number", unique = true, length = 30)
	private String orderNumber;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private OrderStatus status;

	@Column(nullable = false)
	private Integer totalAmount;

	@Column(nullable = false)
	private String shippingAddress;

	@Builder
	private Order(User user, OrderStatus status, Integer totalAmount, String shippingAddress) {
		this.user = user;
		this.status = status;
		this.totalAmount = totalAmount;
		this.shippingAddress = shippingAddress;
	}

	public void updateOrderNumber(String orderNumber) {
		this.orderNumber = orderNumber;
	}

	public boolean isOwnedBy(Long userId) {
		return this.user != null && userId != null && userId.equals(this.user.getId());
	}

	public void markPaid() {
		if (this.status != OrderStatus.PENDING) {
			throw new IllegalStateException("주문 대기 상태만 결제 완료로 전환할 수 있습니다.");
		}
		this.status = OrderStatus.PAID;
	}

	public void cancelPending() {
		if (this.status != OrderStatus.PENDING) {
			throw new IllegalStateException("주문 대기 상태만 주문 실패로 전환할 수 있습니다.");
		}
		this.status = OrderStatus.CANCELLED;
	}

	public void markRefunded() {
		if (this.status != OrderStatus.PAID) {
			throw new IllegalStateException("결제 완료 상태만 환불 처리할 수 있습니다.");
		}
		this.status = OrderStatus.REFUNDED;
	}
}