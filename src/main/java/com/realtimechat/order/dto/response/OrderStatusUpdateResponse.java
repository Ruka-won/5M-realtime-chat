package com.realtimechat.order.dto.response;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class OrderStatusUpdateResponse {

	private final Long orderId;
	private final OrderStatus status;
}
