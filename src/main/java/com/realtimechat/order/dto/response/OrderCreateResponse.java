package com.realtimechat.order.dto.response;

import com.realtimechat.order.enums.OrderStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 주문 생성 응답이다. */
@Getter
@RequiredArgsConstructor
public class OrderCreateResponse {

	private final Long orderId;
	private final Integer totalAmount;
	private final OrderStatus orderStatus;
	private final String paymentId;
}