package com.realtimechat.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.cart.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
}
