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

/** 장바구니 컨트롤러이다. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/carts")
public class CartController {

	private final CartService cartService;

	/**
	 * 장바구니에 상품을 담는다.
	 *
	 * @param userId 회원 ID
	 * @param request 담기 요청
	 * @return 담기 응답
	 */
	@PostMapping("/items")
	public ResponseEntity<ApiResponse<CartItemCreateResponse>> createCartItem(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody CartItemCreateRequest request
	) {
		// 서비스 처리
		CartItemCreateResponse response = cartService.createCartItem(userId, request);

		// 반환
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	/**
	 * 내 장바구니를 조회한다.
	 *
	 * @param userId 회원 ID
	 * @param pageable 페이지 정보
	 * @return 장바구니 응답
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<CartResponse>> getCart(
		@AuthenticationPrincipal Long userId,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
	) {
		// 서비스 처리
		CartResponse response = cartService.getCart(userId, pageable);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 장바구니 수량을 바꾼다.
	 *
	 * @param userId 회원 ID
	 * @param cartItemId 장바구니 항목 ID
	 * @param request 수량 변경 요청
	 * @return 수량 변경 응답
	 */
	@PatchMapping("/items/{cartItemId}")
	public ResponseEntity<ApiResponse<CartItemUpdateResponse>> updateCartItemQuantity(
		@AuthenticationPrincipal Long userId,
		@PathVariable Long cartItemId,
		@Valid @RequestBody CartItemUpdateRequest request
	) {
		// 서비스 처리
		CartItemUpdateResponse response =
			cartService.updateCartItemQuantity(userId, cartItemId, request);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 장바구니 상품을 삭제한다.
	 *
	 * @param userId 회원 ID
	 * @param cartItemId 장바구니 항목 ID
	 * @return 응답
	 */
	@DeleteMapping("/items/{cartItemId}")
	public ResponseEntity<Void> deleteCartItem(
		@AuthenticationPrincipal Long userId,
		@PathVariable Long cartItemId
	) {
		// 서비스 처리
		cartService.deleteCartItem(userId, cartItemId);

		// 반환
		return ResponseEntity.noContent().build();
	}
}
