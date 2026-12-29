package com.realtimechat.admin.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.admin.dto.response.AdminDashboardResponse;
import com.realtimechat.admin.service.AdminDashboardService;
import com.realtimechat.common.response.ApiResponse;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 대시보드 API입니다. 관리자와 최고 관리자만 호출할 수 있습니다. (SecurityConfig /admin/**)
 */
@RestController
@RequiredArgsConstructor
public class AdminDashboardController {

	private final AdminDashboardService adminDashboardService;

	/**
	 * 기간 안의 매출, 주문 건수, 환불 건수, 일별 매출을 조회합니다.
	 *
	 * @param from 시작일 (yyyy-MM-dd)
	 * @param to 종료일 (yyyy-MM-dd)
	 * @return 200과 대시보드 정보
	 */
	@GetMapping("/admin/dashboard")
	public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
	) {
		AdminDashboardResponse response = adminDashboardService.findDashboard(from, to);
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
