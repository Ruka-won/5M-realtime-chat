package com.realtimechat.admin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.dto.AdminSalesRow;
import com.realtimechat.admin.dto.response.AdminDailySalesResponse;
import com.realtimechat.admin.dto.response.AdminDashboardResponse;
import com.realtimechat.admin.repository.AdminDashboardRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.order.enums.OrderStatus;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 대시보드의 매출, 주문 건수, 환불 건수, 일별 매출을 계산합니다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardService {

	// 결제까지 된 주문 상태 (환불된 주문도 한 번은 결제된 주문이라 포함)
	private static final List<OrderStatus> PAID_STATUSES = List.of(OrderStatus.PAID, OrderStatus.REFUNDED);

	private final AdminDashboardRepository adminDashboardRepository;

	/**
	 * 기간 안의 매출(결제 금액 - 환불 금액), 주문 건수, 환불 건수, 일별 매출을 조회합니다.
	 * 결제 금액은 주문일, 환불 금액은 환불한 날 기준입니다.
	 *
	 * @param from 시작일 (포함)
	 * @param to 종료일 (포함)
	 * @return 매출, 주문 건수, 환불 건수, 일별 매출
	 * @throws BusinessException 시작일이 종료일보다 늦은 경우 (M009)
	 */
	public AdminDashboardResponse findDashboard(LocalDate from, LocalDate to) {
		// 1. 기간 확인
		if (from.isAfter(to)) {
			throw new BusinessException(ErrorCode.INVALID_DASHBOARD_PERIOD);
		}

		// 2. 조회 범위: 시작일 0시부터 종료일 다음 날 0시 전까지
		LocalDateTime start = from.atStartOfDay();
		LocalDateTime end = to.plusDays(1).atStartOfDay();

		// 3. 기간 안의 결제 완료 주문과 환불 조회
		List<AdminSalesRow> paidOrders = adminDashboardRepository.findPaidOrders(PAID_STATUSES, start, end);
		List<AdminSalesRow> refunds = adminDashboardRepository.findRefunds(start, end);

		// 4. 기간 매출 = 결제 금액 합 - 환불 금액 합
		long sales = sumAmount(paidOrders) - sumAmount(refunds);

		// 5. 일별 매출 표 만들기 (날짜 -> 그날 매출), TreeMap은 날짜순으로 자동 정렬
		Map<LocalDate, Long> dailySales = new TreeMap<>();

		// 5-1. 결제 금액은 주문한 날에 더하기
		for (AdminSalesRow order : paidOrders) {
			LocalDate date = order.getOccurredAt().toLocalDate();
			long current = dailySales.getOrDefault(date, 0L);
			dailySales.put(date, current + order.getAmount());
		}

		// 5-2. 환불 금액은 환불한 날에 빼기
		for (AdminSalesRow refund : refunds) {
			LocalDate date = refund.getOccurredAt().toLocalDate();
			long current = dailySales.getOrDefault(date, 0L);
			dailySales.put(date, current - refund.getAmount());
		}

		// 5-3. 표를 응답 목록으로 바꾸기
		List<AdminDailySalesResponse> daily = new ArrayList<>();
		for (Map.Entry<LocalDate, Long> entry : dailySales.entrySet()) {
			daily.add(new AdminDailySalesResponse(entry.getKey(), entry.getValue()));
		}

		// 6. 결과 반환 (주문 건수, 환불 건수는 조회한 목록의 개수)
		return new AdminDashboardResponse(sales, paidOrders.size(), refunds.size(), daily);
	}

	/**
	 * 목록의 금액을 모두 더합니다.
	 *
	 * @param rows 금액이 담긴 목록
	 * @return 금액 합계
	 */
	private long sumAmount(List<AdminSalesRow> rows) {
		long total = 0;
		for (AdminSalesRow row : rows) {
			total += row.getAmount();
		}
		return total;
	}
}
