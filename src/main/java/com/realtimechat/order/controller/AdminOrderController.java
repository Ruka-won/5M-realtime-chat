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

/** 관리자 주문 조회·상태 변경 컨트롤러이다. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class AdminOrderController {

	private final OrderService orderService;

	/**
	 * 관리자 주문 목록을 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param keyword 검색어
	 * @param status 주문 상태
	 * @param page 페이지 번호
	 * @param size 페이지 크기
	 * @return 주문 목록 응답
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<AdminOrderPageResponse>> getAdminOrders(
		@AuthenticationPrincipal Long userId,
		@RequestParam(required = false) String keyword,
		@RequestParam(required = false) OrderStatus status,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		// 서비스 처리
		AdminOrderPageResponse response = orderService.getAdminOrders(
			userId,
			keyword,
			status,
			PageRequest.of(page, size)
		);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 주문 상태를 변경한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param orderId 주문 ID
	 * @param request 상태 변경 요청
	 * @return 상태 변경 응답
	 */
	@PatchMapping("/{orderId}/status")
	public ResponseEntity<ApiResponse<OrderStatusUpdateResponse>> updateOrderStatus(
		@AuthenticationPrincipal Long userId,
		@PathVariable("orderId") Long orderId,
		@Valid @RequestBody OrderStatusUpdateRequest request
	) {
		// 서비스 처리
		OrderStatusUpdateResponse response =
			orderService.updateOrderStatus(userId, orderId, request);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}