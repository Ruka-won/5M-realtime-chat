package com.realtimechat.product.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.product.dto.request.ProductCreateRequest;
import com.realtimechat.product.dto.response.ProductCreateResponse;
import com.realtimechat.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

	private final ProductService productService;

	@PostMapping
	public ResponseEntity<ProductCreateResponse> createPrdoucts(
		@Valid @RequestBody ProductCreateRequest request
	) {
		// 1. 서비스 호출로 상품 생성
		ProductCreateResponse response = productService.createProducts(request);

		// 2. 생성된 리소스 응답 반환
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
}
