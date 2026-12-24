package com.realtimechat.order.dto.response;

import java.time.LocalDateTime;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class OrderListResponse {

	private final Long orderId;

	private final OrderStatus status;

	private final LocalDateTime createdAt;

}