package com.realtimechat.order.dto.response;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 관리자 주문 목록 응답 항목이다. */
@Getter
@RequiredArgsConstructor
public class AdminOrderListResponse {

	private final Long orderId;
	private final String orderNumber;
	private final String userEmail;
	private final OrderStatus status;
	private final Integer totalAmount;
}