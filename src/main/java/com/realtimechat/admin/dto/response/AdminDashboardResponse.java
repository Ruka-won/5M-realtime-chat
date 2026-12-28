package com.realtimechat.admin.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 대시보드 응답: 기간 매출, 주문 건수, 환불 건수, 일별 매출
 */
@Getter
@RequiredArgsConstructor
public class AdminDashboardResponse {

	private final long sales;
	private final long orderCount;
	private final long refundCount;
	private final List<AdminDailySalesResponse> daily;
}
