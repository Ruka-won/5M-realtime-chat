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

/** 주문 생성·조회 컨트롤러이다. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

	private final OrderService orderService;

	/**
	 * 주문을 생성한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param request 주문 생성 요청
	 * @return 주문 생성 응답
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<OrderCreateResponse>> createOrder(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody OrderCreateRequest request
	) {
		// 서비스 처리
		OrderCreateResponse response = orderService.createOrder(userId, request);

		// 반환
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	/**
	 * 내 주문 목록을 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param pageable 페이지 정보
	 * @return 주문 목록 응답
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<OrderListResponse>>> getOrders(
		@AuthenticationPrincipal Long userId,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 서비스 처리
		PageResponse<OrderListResponse> response = orderService.getOrders(userId, pageable);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 내 주문 상세를 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param orderId 주문 ID
	 * @return 주문 상세 응답
	 */
	@GetMapping("/{orderId}")
	public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrderDetail(
		@AuthenticationPrincipal Long userId,
		@PathVariable("orderId") Long orderId
	) {
		// 서비스 처리
		OrderDetailResponse response = orderService.getOrderDetail(userId, orderId);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}