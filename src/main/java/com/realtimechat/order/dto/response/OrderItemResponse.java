package com.realtimechat.order.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 주문 항목 응답이다. */
@Getter
@RequiredArgsConstructor
public class OrderItemResponse {

	private final Long orderItemId;
	private final Long productId;
	private final String productName;
	private final Integer unitPrice;
	private final Integer quantity;
}