package com.realtimechat.order.enums;

/** 주문 상태이다. */
public enum OrderStatus {
	/** 주문 대기 */
	PENDING,
	/** 결제 완료 */
	PAID,
	/** 주문 실패 */
	CANCELLED,
	/** 환불 완료 */
	REFUNDED
}