package com.realtimechat.order.dto.request;

import com.realtimechat.order.enums.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class OrderStatusUpdateRequest {

	@NotNull(message = "주문 상태는 필수입니다.")
	private final OrderStatus status;

	public OrderStatusUpdateRequest(OrderStatus status) {
		this.status = status;
	}
}
