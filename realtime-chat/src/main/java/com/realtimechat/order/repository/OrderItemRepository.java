package com.realtimechat.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.order.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
