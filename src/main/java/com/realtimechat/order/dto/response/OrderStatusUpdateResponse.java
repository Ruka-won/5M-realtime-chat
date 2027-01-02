package com.realtimechat.order.dto.response;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 관리자 주문 상태 변경 응답이다. */
@Getter
@RequiredArgsConstructor
public class OrderStatusUpdateResponse {

	private final Long orderId;
	private final OrderStatus status;
}