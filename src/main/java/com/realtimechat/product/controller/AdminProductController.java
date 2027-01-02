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

/** 관리자 상품 등록·조회·수정·삭제 컨트롤러이다. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class AdminProductController {

	private final ProductService productService;

	/**
	 * 상품을 등록한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param request 상품 등록 요청
	 * @return 상품 등록 응답
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<ProductCreateResponse>> createProduct(
		@AuthenticationPrincipal Long userId,
		@Valid @RequestBody ProductCreateRequest request
	) {
		// 서비스 처리
		ProductCreateResponse response = productService.createProduct(userId, request);

		// 반환
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created(response));
	}

	/**
	 * 관리자 상품 목록을 조회한다.
	 *
	 * @param keyword 검색어
	 * @param status 상품 상태
	 * @param saleType 판매 유형
	 * @param pageable 페이지 정보
	 * @return 상품 목록 응답
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<ProductListResponse>>> getProducts(
		@RequestParam(required = false) String keyword,
		@RequestParam(required = false) ProductStatus status,
		@RequestParam(required = false) SaleType saleType,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
	) {
		// 서비스 처리
		PageResponse<ProductListResponse> response = productService.getAdminProducts(keyword, status, saleType, pageable);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 상품을 수정한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param productId 상품 ID
	 * @param request 상품 수정 요청
	 * @return 상품 수정 응답
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN, 상품이 없으면 PRODUCT_NOT_FOUND
	 */
	@PatchMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductUpdateResponse>> updateProduct(
		@AuthenticationPrincipal Long userId,
		@PathVariable("productId") Long productId,
		@Valid @RequestBody ProductUpdateRequest request
	) {
		// 서비스 처리
		ProductUpdateResponse response = productService.updateProduct(userId, productId, request);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	/**
	 * 상품을 삭제한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param productId 상품 ID
	 * @return 내용 없는 응답
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN, 상품이 없으면 PRODUCT_NOT_FOUND
	 */
	@DeleteMapping("/{productId}")
	public ResponseEntity<Void> deleteProduct(
		@AuthenticationPrincipal Long userId,
		@PathVariable("productId") Long productId
	) {
		// 서비스 처리
		productService.deleteProduct(userId, productId);
		// 반환
		return ResponseEntity.noContent().build();
	}

	/**
	 * 상품 상세를 조회한다.
	 *
	 * @param productId 상품 ID
	 * @return 상품 상세 응답
	 * @throws BusinessException 상품이 없으면 PRODUCT_NOT_FOUND
	 */
	@GetMapping("/{productId}")
	public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(@PathVariable("productId") Long productId) {
		// 서비스 처리
		ProductDetailResponse response = productService.getProductDetail(productId);

		// 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}