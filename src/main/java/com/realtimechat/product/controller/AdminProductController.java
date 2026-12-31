package com.realtimechat.product.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.product.dto.request.ProductCreateRequest;
import com.realtimechat.product.dto.request.ProductUpdateRequest;
import com.realtimechat.product.dto.response.ProductCreateResponse;
import com.realtimechat.product.dto.response.ProductDetailResponse;
import com.realtimechat.product.dto.response.ProductListResponse;
import com.realtimechat.product.dto.response.ProductUpdateResponse;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;
import com.realtimechat.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class AdminProductController {

	private final ProductService productService;

	@PostMapping
	public ResponseEntity<ApiResponse<ProductCreateResponse>> createProduct(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody ProductCreateRequest request
	) {
		// 서비스 호출로 상품 생성
		ProductCreateResponse response = productService.createProduct(userId, request);

		// 공통 응답 DTO 반환
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<ProductListResponse>>> getProducts(
		@RequestParam(required = false) String keyword,
		@RequestParam(required = false) ProductStatus status,
		@RequestParam(required = false) SaleType saleType,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 서비스 호출로 상품 목록 조회
		PageResponse<ProductListResponse> response = productService.getAdminProducts(keyword, status, saleType, pageable);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@PatchMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductUpdateResponse>> updateProduct(
		@AuthenticationPrincipal Long userId,
		@PathVariable("productId") Long productId,
		@Valid @RequestBody ProductUpdateRequest request
	) {
		// 서비스 호출로 상품 수정
		ProductUpdateResponse response = productService.updateProduct(userId, productId, request);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@DeleteMapping("/{productId}")
	public ResponseEntity<Void> deleteProduct(
		@AuthenticationPrincipal Long userId,
		@PathVariable("productId") Long productId
	) {
		// 서비스 호출로 상품 삭제
		productService.deleteProduct(userId, productId);
		// 응답 반환
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(@PathVariable("productId") Long productId) {
		// 서비스 호출로 상품 단건 조회
		ProductDetailResponse response = productService.getProductDetail(productId);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
