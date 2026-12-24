package com.realtimechat.product.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.realtimechat.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

	private final ProductService productService;

	@PostMapping
	public ResponseEntity<ApiResponse<ProductCreateResponse>> createProduct(
		@Valid @RequestBody ProductCreateRequest request
	) {
		ProductCreateResponse response = productService.createProduct(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<ProductListResponse>>> getProducts(
		@RequestParam(required = false) String keyword,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		PageResponse<ProductListResponse> response = productService.getProducts(keyword, pageable);

		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@PatchMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductUpdateResponse>> updateProduct(
		@PathVariable("productId") Long productId,
		@Valid @RequestBody ProductUpdateRequest request
	) {
		ProductUpdateResponse response = productService.updateProduct(productId, request);

		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@GetMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(
		@PathVariable("productId") Long productId
	) {
		ProductDetailResponse response = productService.getProductDetail(productId);

		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
