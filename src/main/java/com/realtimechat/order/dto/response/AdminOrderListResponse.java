package com.realtimechat.order.dto.response;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class AdminOrderListResponse {

	private final Long orderId;
	private final String orderNumber;
	private final String userEmail;
	private final OrderStatus status;
	private final Integer totalAmount;
}
