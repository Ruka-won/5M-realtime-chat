package com.realtimechat.cart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.cart.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
	Optional<Cart> findByUserIdAndDeletedAtIsNull(Long userId);
}
