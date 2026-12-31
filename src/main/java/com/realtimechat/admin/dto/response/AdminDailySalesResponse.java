package com.realtimechat.admin.dto.response;

import java.time.LocalDate;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 대시보드 일별 매출 (하루 결제 금액 - 하루 환불 금액)
 */
@Getter
@RequiredArgsConstructor
public class AdminDailySalesResponse {

	private final LocalDate date;
	private final long sales;
}
