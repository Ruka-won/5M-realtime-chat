package com.realtimechat.admin.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 대시보드 계산용 한 줄: 발생 시간(주문 시간 또는 환불 시간)과 금액
 */
@Getter
@RequiredArgsConstructor
public class AdminSalesRow {

	private final LocalDateTime occurredAt;
	private final Integer amount;
}
