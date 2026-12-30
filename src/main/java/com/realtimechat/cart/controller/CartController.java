package com.realtimechat.cart.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.cart.dto.request.CartItemCreateRequest;
import com.realtimechat.cart.dto.request.CartItemUpdateRequest;
import com.realtimechat.cart.dto.response.CartItemCreateResponse;
import com.realtimechat.cart.dto.response.CartItemUpdateResponse;
import com.realtimechat.cart.dto.response.CartResponse;
import com.realtimechat.cart.service.CartService;
import com.realtimechat.common.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/carts")
public class CartController {

	private final CartService cartService;

	@PostMapping("/items")
	public ResponseEntity<ApiResponse<CartItemCreateResponse>> createCartItem(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody CartItemCreateRequest request
	) {
		// 서비스 호출로 장바구니에 상품 담기
		CartItemCreateResponse response = cartService.createCartItem(userId, request);

		// 공통 응답 DTO 반환
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<CartResponse>> getCart(
		@AuthenticationPrincipal Long userId,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
	) {
		// 서비스 호출로 내 장바구니 조회
		CartResponse response = cartService.getCart(userId, pageable);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@PatchMapping("/items/{cartItemId}")
	public ResponseEntity<ApiResponse<CartItemUpdateResponse>> updateCartItemQuantity(
		@AuthenticationPrincipal Long userId,
		@PathVariable Long cartItemId,
		@Valid @RequestBody CartItemUpdateRequest request
	) {
		// 서비스 호출로 장바구니 상품 수량 변경
		CartItemUpdateResponse response =
			cartService.updateCartItemQuantity(userId, cartItemId, request);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@DeleteMapping("/items/{cartItemId}")
	public ResponseEntity<Void> deleteCartItem(
		@AuthenticationPrincipal Long userId,
		@PathVariable Long cartItemId
	) {
		// 서비스 호출로 장바구니 상품 삭제
		cartService.deleteCartItem(userId, cartItemId);

		// 응답 반환
		return ResponseEntity.noContent().build();
	}
}
