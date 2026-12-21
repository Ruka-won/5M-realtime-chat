package com.realtimechat.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
