package com.realtimechat.order.dto.request;

import com.realtimechat.order.enums.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

/** 관리자 주문 상태 변경 요청이다. */
@Getter
public class OrderStatusUpdateRequest {

	@NotNull(message = "주문 상태는 필수입니다.")
	private final OrderStatus status;

	public OrderStatusUpdateRequest(OrderStatus status) {
		this.status = status;
	}
}