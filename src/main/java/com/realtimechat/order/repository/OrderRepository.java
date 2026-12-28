package com.realtimechat.order.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

	Page<Order> findAllByUserIdAndDeletedAtIsNull(Long userId, Pageable pageable);

	Optional<Order> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);
}