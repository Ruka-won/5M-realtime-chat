package com.realtimechat.product.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.product.dto.response.ProductDetailResponse;
import com.realtimechat.product.dto.response.ProductListResponse;
import com.realtimechat.product.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<ProductListResponse>>> getProducts(
		@AuthenticationPrincipal Long userId,
		@RequestParam(required = false) String keyword,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 서비스 호출로 상품 목록 조회 (keyword가 있으면 상품명 검색, 로그인 회원이면 검색 기록에 회원 저장)
		PageResponse<ProductListResponse> response = productService.getProducts(userId, keyword, pageable);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@GetMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(
		@PathVariable("productId") Long productId) {
		// 서비스 호출로 상품 단건 조회
		ProductDetailResponse response = productService.getProductDetail(productId);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
