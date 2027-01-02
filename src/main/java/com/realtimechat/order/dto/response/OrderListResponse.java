package com.realtimechat.order.dto.response;

import java.time.LocalDateTime;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 내 주문 목록 응답 항목이다. */
@Getter
@RequiredArgsConstructor
public class OrderListResponse {

	private final Long orderId;
	private final OrderStatus status;
	private final LocalDateTime createdAt;
}