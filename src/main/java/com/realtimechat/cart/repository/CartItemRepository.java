package com.realtimechat.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.cart.entity.CartItem;

/** 장바구니 항목 리포지토리이다. */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

	/**
	 * 장바구니 항목을 찾는다.
	 *
	 * @param id 항목 ID
	 * @return 장바구니 항목
	 */
	Optional<CartItem> findByIdAndDeletedAtIsNull(Long id);

	/**
	 * 담긴 상품을 찾는다.
	 *
	 * @param cartId 장바구니 ID
	 * @param productId 상품 ID
	 * @return 장바구니 항목
	 */
	Optional<CartItem> findByCartIdAndProductIdAndDeletedAtIsNull(Long cartId, Long productId);

	/**
	 * 장바구니 항목을 조회한다.
	 *
	 * @param cartId 장바구니 ID
	 * @param pageable 페이지 정보
	 * @return 항목 페이지
	 */
	Page<CartItem> findAllByCartIdAndDeletedAtIsNullAndProductDeletedAtIsNull(Long cartId, Pageable pageable);

	/**
	 * 장바구니 항목 전체를 조회한다.
	 *
	 * @param cartId 장바구니 ID
	 * @return 항목 목록
	 */
	List<CartItem> findAllByCartIdAndDeletedAtIsNull(Long cartId);
}
