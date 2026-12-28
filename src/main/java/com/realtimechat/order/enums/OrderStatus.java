package com.realtimechat.order.enums;

public enum OrderStatus {
	/** 결제대기 */
	PENDING,
	/** 주문완료 */
	PAID,
	/** 주문실패 */
	CANCELLED,
	/** 환불완료 */
	REFUNDED
}
