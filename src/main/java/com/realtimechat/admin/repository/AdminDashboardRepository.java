package com.realtimechat.admin.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.realtimechat.admin.dto.AdminSalesRow;
import com.realtimechat.order.entity.Order;
import com.realtimechat.order.enums.OrderStatus;

/**
 * 대시보드 계산용 조회 전용 Repository (orders, refunds를 읽기만 함)
 */
public interface AdminDashboardRepository extends Repository<Order, Long> {

	/**
	 * 기간 안에 주문된 결제 완료 주문의 주문 시간과 총 금액을 조회합니다.
	 *
	 * @param statuses 결제까지 된 주문 상태 (PAID, REFUNDED)
	 * @param start 기간 시작 (포함)
	 * @param end 기간 끝 (미포함)
	 * @return 주문 시간과 총 금액 목록
	 */
	@Query("SELECT new com.realtimechat.admin.dto.AdminSalesRow(o.createdAt, o.totalAmount) "
		+ "FROM Order o "
		+ "WHERE o.status IN :statuses AND o.createdAt >= :start AND o.createdAt < :end")
	List<AdminSalesRow> findPaidOrders(
		@Param("statuses") List<OrderStatus> statuses,
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);

	/**
	 * 기간 안에 환불된 주문의 환불 시간과 주문 총 금액을 조회합니다. (전액 환불)
	 *
	 * @param start 기간 시작 (포함)
	 * @param end 기간 끝 (미포함)
	 * @return 환불 시간과 환불 금액 목록
	 */
	@Query("SELECT new com.realtimechat.admin.dto.AdminSalesRow(r.createdAt, r.order.totalAmount) "
		+ "FROM Refund r "
		+ "WHERE r.createdAt >= :start AND r.createdAt < :end")
	List<AdminSalesRow> findRefunds(
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);
}
