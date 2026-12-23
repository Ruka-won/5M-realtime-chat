package com.realtimechat.cart.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.cart.dto.request.CartItemCreateRequest;
import com.realtimechat.cart.dto.response.CartItemCreateResponse;
import com.realtimechat.cart.entity.Cart;
import com.realtimechat.cart.entity.CartItem;
import com.realtimechat.cart.repository.CartItemRepository;
import com.realtimechat.cart.repository.CartRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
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

		// 1. 요청 데이터 꺼내기
		Long productId = request.getProductId();
		Integer quantity = request.getQuantity();

		// 2. 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 3. 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 4. 상품 판매 상태 확인
		if (product.getStatus() == ProductStatus.SOLDOUT) {
			throw new BusinessException(ErrorCode.PRODUCT_SOLD_OUT);

		}

		if (product.getStatus() != ProductStatus.ON_SALE) {
			throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE);
		}

		// 5. 장바구니 조회, 없으면 새로 생성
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

		// 6. 같은 상품이 이미 담겨 있는지 조회
		Optional<CartItem> optionalCartItem = cartItemRepository
			.findByCartIdAndProductIdAndDeletedAtIsNull(cart.getId(), productId);

		CartItem cartItem;

		if (optionalCartItem.isPresent()) {
			// 6-1. 이미 있으면 수량만 더하기
			cartItem = optionalCartItem.get();
			cartItem.addQuantity(quantity);
		} else {
			// 6-2. 없으면 새 장바구니 항목 생성
			CartItem newCartItem = CartItem.builder()
				.cart(cart)
				.user(user)
				.product(product)
				.quantity(quantity)
				.build();

			cartItem = cartItemRepository.save(newCartItem);
		}

		// 7. 결과 반환
		return new CartItemCreateResponse(
			cartItem.getId(),
			cartItem.getQuantity()
		);
	}
}

