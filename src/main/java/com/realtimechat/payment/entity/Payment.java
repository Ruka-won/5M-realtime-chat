package com.realtimechat.payment.entity;

import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.order.entity.Order;
import com.realtimechat.payment.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "payments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id", unique = true)
	private Order order;

	@Column(nullable = false, unique = true, length = 64)
	private String paymentId;

	@Column(nullable = false)
	private Integer amount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private PaymentStatus status;

	@Builder
	private Payment(Order order, String paymentId, Integer amount, PaymentStatus status) {
		this.order = order;
		this.paymentId = paymentId;
		this.amount = amount;
		this.status = status;
	}

	public void linkOrder(Order order) {
		this.order = order;
	}

	public void markPaid(String paymentId, Integer amount) {
		this.paymentId = paymentId;
		this.amount = amount;
		this.status = PaymentStatus.PAID;
	}

	public void markCancelled() {
		this.status = PaymentStatus.CANCELLED;
	}
	public void markRefunded() {
		markCancelled();
	}
}