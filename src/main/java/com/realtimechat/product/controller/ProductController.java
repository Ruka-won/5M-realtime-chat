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

/** 상품 목록·상세 조회 컨트롤러이다. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	/**
	 * 상품 목록을 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param keyword 검색어
	 * @param pageable 페이지 정보
	 * @return 상품 목록 응답
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<ProductListResponse>>> getProducts(
		@AuthenticationPrincipal Long userId,
		@RequestParam(required = false) String keyword,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 서비스 처리
		PageResponse<ProductListResponse> response = productService.getProducts(userId, keyword, pageable);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 상품 상세를 조회한다.
	 *
	 * @param productId 상품 ID
	 * @return 상품 상세 응답
	 * @throws BusinessException 상품이 없으면 PRODUCT_NOT_FOUND
	 */
	@GetMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(
		@PathVariable("productId") Long productId) {
		// 서비스 처리
		ProductDetailResponse response = productService.getProductDetail(productId);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}