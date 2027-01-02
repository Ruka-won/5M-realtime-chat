package com.realtimechat.order.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 내 주문 단건 조회 응답이다. */
@Getter
@RequiredArgsConstructor
public class OrderDetailResponse {

	private final Long orderId;
	private final OrderStatus status;
	private final Integer totalAmount;
	private final String shippingAddress;
	private final LocalDateTime createdAt;
	private final List<OrderItemResponse> items;
}