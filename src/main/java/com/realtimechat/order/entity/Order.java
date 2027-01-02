package com.realtimechat.order.entity;

import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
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

/** 주문 엔티티이다. */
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

	/**
	 * 주문번호를 지정한다.
	 *
	 * @param orderNumber 주문번호
	 */
	public void updateOrderNumber(String orderNumber) {
		this.orderNumber = orderNumber;
	}

	/**
	 * 본인 주문인지 확인한다.
	 *
	 * @param userId 회원 ID
	 * @return 본인 주문이면 true
	 */
	public boolean isOwnedBy(Long userId) {
		return this.user != null && userId != null && userId.equals(this.user.getId());
	}

	/**
	 * 결제 완료 상태로 변경한다.
	 *
	 * @throws BusinessException 주문 대기 상태가 아닌 경우
	 */
	public void markPaid() {
		// 상태 확인
		if (this.status != OrderStatus.PENDING) {
			throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
		}

		// 상태 변경
		this.status = OrderStatus.PAID;
	}

	/**
	 * 주문 실패 상태로 변경한다.
	 *
	 * @throws BusinessException 주문 대기 상태가 아닌 경우
	 */
	public void cancelPending() {
		// 상태 확인
		if (this.status != OrderStatus.PENDING) {
			throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
		}

		// 상태 변경
		this.status = OrderStatus.CANCELLED;
	}

	/**
	 * 환불 완료 상태로 변경한다.
	 *
	 * @throws BusinessException 결제 완료 상태가 아닌 경우
	 */
	public void markRefunded() {
		// 상태 확인
		if (this.status != OrderStatus.PAID) {
			throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
		}

		// 상태 변경
		this.status = OrderStatus.REFUNDED;
	}
}
