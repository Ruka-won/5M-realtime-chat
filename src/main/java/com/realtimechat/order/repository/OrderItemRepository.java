package com.realtimechat.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.order.entity.OrderItem;

/** 주문 항목 리포지토리이다. */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	/**
	 * 주문 항목 목록을 조회한다.
	 *
	 * @param orderId 주문 ID
	 * @return 주문 항목 목록
	 */
	List<OrderItem> findAllByOrderIdAndDeletedAtIsNullOrderByIdAsc(Long orderId);

	/**
	 * 여러 주문의 항목 목록을 조회한다.
	 *
	 * @param orderIds 주문 ID 목록
	 * @return 주문 항목 목록
	 */
	List<OrderItem> findAllByOrderIdInAndDeletedAtIsNullOrderByIdAsc(List<Long> orderIds);
}