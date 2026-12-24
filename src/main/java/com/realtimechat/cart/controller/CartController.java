package com.realtimechat.cart.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.cart.dto.request.CartItemCreateRequest;
import com.realtimechat.cart.dto.response.CartItemCreateResponse;
import com.realtimechat.cart.dto.response.CartResponse;
import com.realtimechat.cart.service.CartService;
import com.realtimechat.common.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;

	@PostMapping("/items")
	public ResponseEntity<ApiResponse<CartItemCreateResponse>> createCartItem(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody CartItemCreateRequest request
	) {
		CartItemCreateResponse response = cartService.createCartItem(userId, request);

		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<CartResponse>> getCart(
		@AuthenticationPrincipal Long userId,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
	) {
		CartResponse response = cartService.getCart(userId, pageable);

		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}