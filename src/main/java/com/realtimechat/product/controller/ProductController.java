package com.realtimechat.product.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.product.dto.response.ProductDetailResponse;
import com.realtimechat.product.dto.response.ProductListResponse;
import com.realtimechat.product.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	@GetMapping()
	public ResponseEntity<ProductListResponse> getProducts(
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 1. 관리자 상품 목록 조회
		ProductListResponse response = productService.getProducts(pageable);

		// 2. HTTP 200과 DTO 직접 반환
		return ResponseEntity.ok(response);
	}
	@GetMapping("/{productId}")
	public ResponseEntity<ProductDetailResponse> getProductDetail(@PathVariable ("productId") Long productId) {
		// 1. 단건 상품 조회 서비스 호출
		ProductDetailResponse response = productService.getProductDetail(productId);

		// 2. 200 OK 응답 반환
		return ResponseEntity.ok(response);
	}
}