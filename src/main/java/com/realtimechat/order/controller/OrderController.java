package com.realtimechat.order.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.order.dto.request.OrderCreateRequest;
import com.realtimechat.order.dto.response.OrderCreateResponse;
import com.realtimechat.order.dto.response.OrderDetailResponse;
import com.realtimechat.order.dto.response.OrderListResponse;
import com.realtimechat.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<ApiResponse<OrderCreateResponse>> createOrder(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody OrderCreateRequest request
	) {
		// 서비스 호출로 주문 생성
		OrderCreateResponse response = orderService.createOrder(userId, request);

		// 공통 응답 DTO 반환
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<OrderListResponse>>> getOrders(
		@AuthenticationPrincipal Long userId,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 서비스 호출로 내 주문 목록 조회
		PageResponse<OrderListResponse> response = orderService.getOrders(userId, pageable);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@GetMapping("/{orderId}")
	public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrderDetail(
		@AuthenticationPrincipal Long userId,
		@PathVariable("orderId") Long orderId
	) {
		// 서비스 호출로 내 주문 단건 조회
		OrderDetailResponse response = orderService.getOrderDetail(userId, orderId);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
