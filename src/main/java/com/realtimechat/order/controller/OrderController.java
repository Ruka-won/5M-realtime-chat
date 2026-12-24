package com.realtimechat.order.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.order.dto.request.OrderCreateRequest;
import com.realtimechat.order.dto.response.OrderCreateResponse;
import com.realtimechat.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<ApiResponse<OrderCreateResponse>> createOrder(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody OrderCreateRequest request
	) {
		// 1. 주문 생성
		OrderCreateResponse response = orderService.createOrder(userId, request);

		// 2. 응답 반환
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
	}
}
