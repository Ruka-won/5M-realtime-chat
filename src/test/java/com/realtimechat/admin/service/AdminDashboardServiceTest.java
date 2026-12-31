package com.realtimechat.admin.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.realtimechat.admin.dto.AdminSalesRow;
import com.realtimechat.admin.dto.response.AdminDashboardResponse;
import com.realtimechat.admin.repository.AdminDashboardRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

	// 가짜 Repository (DB 없이 원하는 결과를 돌려줌)
	@Mock
	private AdminDashboardRepository adminDashboardRepository;

	// 가짜 Repository를 넣어서 만든 진짜 서비스
	@InjectMocks
	private AdminDashboardService adminDashboardService;

	private static final LocalDate FROM = LocalDate.of(2025, 12, 1);
	private static final LocalDate TO = LocalDate.of(2025, 12, 31);

	// 날짜, 시각, 금액으로 계산용 한 줄 만들기
	private AdminSalesRow row(int day, int hour, int amount) {
		return new AdminSalesRow(LocalDateTime.of(2025, 12, day, hour, 0), amount);
	}

	@Test
	@DisplayName("시작일이 종료일보다 늦으면 M009")
	void findDashboard_invalidPeriod() {
		assertThatThrownBy(() -> adminDashboardService.findDashboard(TO, FROM))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.INVALID_DASHBOARD_PERIOD);
	}

	@Test
	@DisplayName("매출은 결제 금액 합에서 환불 금액 합을 빼고, 건수는 각각 센다")
	void findDashboard_total() {
		given(adminDashboardRepository.findPaidOrders(anyList(), any(), any()))
			.willReturn(List.of(row(1, 10, 10000), row(1, 15, 5000), row(2, 11, 20000)));
		given(adminDashboardRepository.findRefunds(any(), any()))
			.willReturn(List.of(row(3, 9, 20000)));

		AdminDashboardResponse response = adminDashboardService.findDashboard(FROM, TO);

		assertThat(response.getSales()).isEqualTo(15000);
		assertThat(response.getOrderCount()).isEqualTo(3);
		assertThat(response.getRefundCount()).isEqualTo(1);
	}

	@Test
	@DisplayName("일별 매출은 같은 날을 더하고, 환불은 환불한 날에 빼며, 날짜순으로 정렬된다")
	void findDashboard_daily() {
		// 일부러 날짜 순서를 섞어서 넣기
		given(adminDashboardRepository.findPaidOrders(anyList(), any(), any()))
			.willReturn(List.of(row(2, 11, 20000), row(1, 10, 10000), row(1, 15, 5000)));
		given(adminDashboardRepository.findRefunds(any(), any()))
			.willReturn(List.of(row(3, 9, 20000)));

		AdminDashboardResponse response = adminDashboardService.findDashboard(FROM, TO);

		assertThat(response.getDaily()).hasSize(3);
		assertThat(response.getDaily().get(0).getDate()).isEqualTo(LocalDate.of(2025, 12, 1));
		assertThat(response.getDaily().get(0).getSales()).isEqualTo(15000);
		assertThat(response.getDaily().get(1).getDate()).isEqualTo(LocalDate.of(2025, 12, 2));
		assertThat(response.getDaily().get(1).getSales()).isEqualTo(20000);
		assertThat(response.getDaily().get(2).getDate()).isEqualTo(LocalDate.of(2025, 12, 3));
		assertThat(response.getDaily().get(2).getSales()).isEqualTo(-20000);
	}

	@Test
	@DisplayName("주문과 환불이 없으면 매출 0, 건수 0, 일별 매출은 빈 목록")
	void findDashboard_empty() {
		given(adminDashboardRepository.findPaidOrders(anyList(), any(), any())).willReturn(List.of());
		given(adminDashboardRepository.findRefunds(any(), any())).willReturn(List.of());

		AdminDashboardResponse response = adminDashboardService.findDashboard(FROM, TO);

		assertThat(response.getSales()).isZero();
		assertThat(response.getOrderCount()).isZero();
		assertThat(response.getRefundCount()).isZero();
		assertThat(response.getDaily()).isEmpty();
	}

	@Test
	@DisplayName("조회 범위는 시작일 0시부터 종료일 다음 날 0시 전까지")
	void findDashboard_range() {
		given(adminDashboardRepository.findPaidOrders(anyList(), any(), any())).willReturn(List.of());
		given(adminDashboardRepository.findRefunds(any(), any())).willReturn(List.of());

		adminDashboardService.findDashboard(FROM, TO);

		LocalDateTime start = LocalDateTime.of(2025, 12, 1, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 0, 0);
		then(adminDashboardRepository).should().findPaidOrders(anyList(), eq(start), eq(end));
		then(adminDashboardRepository).should().findRefunds(eq(start), eq(end));
	}
}