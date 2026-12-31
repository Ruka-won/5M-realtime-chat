package com.realtimechat.order.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.order.dto.request.OrderStatusUpdateRequest;
import com.realtimechat.order.dto.response.AdminOrderPageResponse;
import com.realtimechat.order.dto.response.OrderStatusUpdateResponse;
import com.realtimechat.order.enums.OrderStatus;
import com.realtimechat.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class AdminOrderController {

	private final OrderService orderService;

	@GetMapping
	public ResponseEntity<ApiResponse<AdminOrderPageResponse>> getAdminOrders(
		@AuthenticationPrincipal Long userId,
		@RequestParam(required = false) String keyword,
		@RequestParam(required = false) OrderStatus status,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		// 서비스 호출로 전체 주문 목록 조회
		AdminOrderPageResponse response = orderService.getAdminOrders(
			userId,
			keyword,
			status,
			PageRequest.of(page, size)
		);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@PatchMapping("/{orderId}/status")
	public ResponseEntity<ApiResponse<OrderStatusUpdateResponse>> updateOrderStatus(
		@AuthenticationPrincipal Long userId,
		@PathVariable("orderId") Long orderId,
		@Valid @RequestBody OrderStatusUpdateRequest request
	) {
		// 서비스 호출로 주문 상태 변경
		OrderStatusUpdateResponse response =
			orderService.updateOrderStatus(userId, orderId, request);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
