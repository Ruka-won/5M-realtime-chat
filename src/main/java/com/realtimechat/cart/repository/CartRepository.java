package com.realtimechat.cart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.cart.entity.Cart;

/** 장바구니 리포지토리이다. */
public interface CartRepository extends JpaRepository<Cart, Long> {

	/**
	 * 회원 장바구니를 찾는다.
	 *
	 * @param userId 회원 ID
	 * @return 장바구니
	 */
	Optional<Cart> findByUserIdAndDeletedAtIsNull(Long userId);
}
