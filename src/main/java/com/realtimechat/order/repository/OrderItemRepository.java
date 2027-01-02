package com.realtimechat.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.order.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	List<OrderItem> findAllByOrderIdAndDeletedAtIsNullOrderByIdAsc(Long orderId);

	List<OrderItem> findAllByOrderIdInAndDeletedAtIsNullOrderByIdAsc(List<Long> orderIds);
}
