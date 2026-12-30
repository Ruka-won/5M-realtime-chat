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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;

	@Transactional
	public CartItemCreateResponse createCartItem(Long userId, CartItemCreateRequest request) {
		// 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 담을 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(request.getProductId())
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 상품 판매 상태 확인
		if (product.getStatus() == ProductStatus.SOLDOUT) {
			throw new BusinessException(ErrorCode.PRODUCT_SOLD_OUT);
		}

		if (product.getStatus() != ProductStatus.ON_SALE) {
			throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE);
		}

		// 장바구니 조회, 없으면 새로 생성
		Optional<Cart> optionalCart = cartRepository.findByUserIdAndDeletedAtIsNull(userId);

		Cart cart;

		if (optionalCart.isPresent()) {
			cart = optionalCart.get();
		} else {
			Cart newCart = Cart.builder()
				.user(user)
				.build();

			cart = cartRepository.save(newCart);
		}

		// 같은 상품이 이미 담겨 있는지 조회
		Optional<CartItem> optionalCartItem = cartItemRepository
			.findByCartIdAndProductIdAndDeletedAtIsNull(cart.getId(), request.getProductId());

		CartItem cartItem;

		if (optionalCartItem.isPresent()) {
			// 이미 있으면 수량만 더하기
			cartItem = optionalCartItem.get();
			cartItem.addQuantity(request.getQuantity());
		} else {
			// 없으면 새 장바구니 항목 생성
			CartItem newCartItem = CartItem.builder()
				.cart(cart)
				.user(user)
				.product(product)
				.quantity(request.getQuantity())
				.build();

			cartItem = cartItemRepository.save(newCartItem);
		}

		// 장바구니 항목 ID와 담긴 수량을 담은 응답 DTO 반환
		return new CartItemCreateResponse(
			cartItem.getId(),
			cartItem.getQuantity()
		);
	}

	public CartResponse getCart(Long userId, Pageable pageable) {
		// 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 장바구니 조회, 없으면 빈 장바구니 반환
		Optional<Cart> optionalCart = cartRepository.findByUserIdAndDeletedAtIsNull(userId);

		if (optionalCart.isEmpty()) {
			return new CartResponse(null, PageResponse.from(Page.empty(pageable)));
		}

		Cart cart = optionalCart.get();

		// 삭제되지 않은 장바구니 항목 페이지 조회
		Page<CartItem> cartItemPage = cartItemRepository
			.findAllByCartIdAndDeletedAtIsNullAndProductDeletedAtIsNull(cart.getId(), pageable);

		// 장바구니 항목을 응답 DTO 페이지로 변환
		Page<CartItemResponse> itemResponsePage = cartItemPage.map(cartItem -> new CartItemResponse(
			cartItem.getId(),
			cartItem.getProduct().getId(),
			cartItem.getProduct().getName(),
			cartItem.getProduct().getPrice(),
			cartItem.getQuantity(),
			cartItem.getProduct().getStatus()
		));

		// 장바구니 ID와 항목 페이지를 담은 응답 DTO 반환
		return new CartResponse(cart.getId(), PageResponse.from(itemResponsePage));
	}

	@Transactional
	public CartItemUpdateResponse updateCartItemQuantity(
		Long userId,
		Long cartItemId,
		CartItemUpdateRequest request
	) {
		// 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 장바구니 항목 조회
		CartItem cartItem = cartItemRepository.findByIdAndDeletedAtIsNull(cartItemId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

		// 다른 회원의 장바구니 항목인지 확인
		if (!cartItem.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 장바구니 상품 수량 변경
		cartItem.updateQuantity(request.getQuantity());

		// 응답 DTO 반환
		return new CartItemUpdateResponse(
			cartItem.getId(),
			cartItem.getQuantity()
		);
	}

	@Transactional
	public void deleteCartItem(Long userId, Long cartItemId) {
		// 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 장바구니 항목 조회
		CartItem cartItem = cartItemRepository.findByIdAndDeletedAtIsNull(cartItemId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

		// 다른 회원의 장바구니 항목인지 확인
		if (!cartItem.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 장바구니 상품 삭제
		cartItemRepository.delete(cartItem);
	}
}