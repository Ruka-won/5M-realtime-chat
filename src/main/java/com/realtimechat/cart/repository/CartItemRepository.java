package com.realtimechat.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.cart.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
	Optional<CartItem> findByIdAndDeletedAtIsNull(Long id);

	Optional<CartItem> findByCartIdAndProductIdAndDeletedAtIsNull(Long cartId, Long productId);

	Page<CartItem> findAllByCartIdAndDeletedAtIsNullAndProductDeletedAtIsNull(Long cartId, Pageable pageable);

	List<CartItem> findAllByCartIdAndDeletedAtIsNull(Long cartId);
}
