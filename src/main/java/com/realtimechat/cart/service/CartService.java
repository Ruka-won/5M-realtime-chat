package com.realtimechat.cart.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.cart.dto.request.CartItemCreateRequest;
import com.realtimechat.cart.dto.request.CartItemUpdateRequest;
import com.realtimechat.cart.dto.response.CartItemCreateResponse;
import com.realtimechat.cart.dto.response.CartItemResponse;
import com.realtimechat.cart.dto.response.CartItemUpdateResponse;
import com.realtimechat.cart.dto.response.CartResponse;
import com.realtimechat.cart.entity.Cart;
import com.realtimechat.cart.entity.CartItem;
import com.realtimechat.cart.repository.CartItemRepository;
import com.realtimechat.cart.repository.CartRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.repository.ProductRepository;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/** 장바구니 서비스이다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;

	/**
	 * 장바구니에 상품을 담는다.
	 *
	 * @param userId 회원 ID
	 * @param request 담기 요청
	 * @return 담기 응답
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED, 상품이 없으면 PRODUCT_NOT_FOUND,
	 *                           품절이면 PRODUCT_SOLD_OUT, 판매 중이 아니면 PRODUCT_NOT_ON_SALE
	 */
	@Transactional
	public CartItemCreateResponse createCartItem(Long userId, CartItemCreateRequest request) {
		// 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(request.getProductId())
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 판매 상태 확인
		if (product.getStatus() == ProductStatus.SOLDOUT) {
			throw new BusinessException(ErrorCode.PRODUCT_SOLD_OUT);
		}

		if (product.getStatus() != ProductStatus.ON_SALE) {
			throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE);
		}

		// 장바구니 조회
		Optional<Cart> optionalCart = cartRepository.findByUserIdAndDeletedAtIsNull(userId);

		Cart cart;

		if (optionalCart.isPresent()) {
			cart = optionalCart.get();
		} else {
			// 없으면 생성
			Cart newCart = Cart.builder()
				.user(user)
				.build();

			cart = cartRepository.save(newCart);
		}

		// 담긴 상품 조회
		Optional<CartItem> optionalCartItem = cartItemRepository
			.findByCartIdAndProductIdAndDeletedAtIsNull(cart.getId(), request.getProductId());

		CartItem cartItem;

		if (optionalCartItem.isPresent()) {
			// 수량 더하기
			cartItem = optionalCartItem.get();
			cartItem.addQuantity(request.getQuantity());
		} else {
			// 항목 생성
			CartItem newCartItem = CartItem.builder()
				.cart(cart)
				.user(user)
				.product(product)
				.quantity(request.getQuantity())
				.build();

			cartItem = cartItemRepository.save(newCartItem);
		}

		// 반환
		return new CartItemCreateResponse(
			cartItem.getId(),
			cartItem.getQuantity()
		);
	}

	/**
	 * 내 장바구니를 조회한다.
	 *
	 * @param userId 회원 ID
	 * @param pageable 페이지 정보
	 * @return 장바구니 응답
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED
	 */
	public CartResponse getCart(Long userId, Pageable pageable) {
		// 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 장바구니 조회
		Optional<Cart> optionalCart = cartRepository.findByUserIdAndDeletedAtIsNull(userId);

		if (optionalCart.isEmpty()) {
			// 빈 장바구니 반환
			return new CartResponse(null, PageResponse.from(Page.empty(pageable)));
		}

		Cart cart = optionalCart.get();

		// 항목 조회
		Page<CartItem> cartItemPage = cartItemRepository
			.findAllByCartIdAndDeletedAtIsNullAndProductDeletedAtIsNull(cart.getId(), pageable);

		// 응답 변환
		Page<CartItemResponse> itemResponsePage = cartItemPage.map(cartItem -> new CartItemResponse(
			cartItem.getId(),
			cartItem.getProduct().getId(),
			cartItem.getProduct().getName(),
			cartItem.getProduct().getPrice(),
			cartItem.getQuantity(),
			cartItem.getProduct().getStatus()
		));

		// 반환
		return new CartResponse(cart.getId(), PageResponse.from(itemResponsePage));
	}

	/**
	 * 장바구니 수량을 바꾼다.
	 *
	 * @param userId 회원 ID
	 * @param cartItemId 장바구니 항목 ID
	 * @param request 수량 변경 요청
	 * @return 수량 변경 응답
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED, 항목이 없으면 CART_ITEM_NOT_FOUND,
	 *                           남의 항목이면 FORBIDDEN
	 */
	@Transactional
	public CartItemUpdateResponse updateCartItemQuantity(
		Long userId,
		Long cartItemId,
		CartItemUpdateRequest request
	) {
		// 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 항목 조회
		CartItem cartItem = cartItemRepository.findByIdAndDeletedAtIsNull(cartItemId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

		// 본인 확인
		if (!cartItem.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 수량 변경
		cartItem.updateQuantity(request.getQuantity());

		// 반환
		return new CartItemUpdateResponse(
			cartItem.getId(),
			cartItem.getQuantity()
		);
	}

	/**
	 * 장바구니 상품을 삭제한다.
	 *
	 * @param userId 회원 ID
	 * @param cartItemId 장바구니 항목 ID
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED, 항목이 없으면 CART_ITEM_NOT_FOUND,
	 *                           남의 항목이면 FORBIDDEN
	 */
	@Transactional
	public void deleteCartItem(Long userId, Long cartItemId) {
		// 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 항목 조회
		CartItem cartItem = cartItemRepository.findByIdAndDeletedAtIsNull(cartItemId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

		// 본인 확인
		if (!cartItem.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 삭제
		cartItemRepository.delete(cartItem);
	}
}
