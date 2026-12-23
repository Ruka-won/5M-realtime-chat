package com.realtimechat.product.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.product.dto.request.ProductCreateRequest;
import com.realtimechat.product.dto.request.ProductUpdateRequest;
import com.realtimechat.product.dto.response.ProductCreateResponse;
import com.realtimechat.product.dto.response.ProductDetailResponse;
import com.realtimechat.product.dto.response.ProductUpdateResponse;
import com.realtimechat.product.dto.response.ProductListResponse;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.entity.SearchHistory;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;
import com.realtimechat.product.repository.ProductRepository;
import com.realtimechat.product.repository.SearchHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;
	private final SearchHistoryRepository searchHistoryRepository;

	@Transactional
	public ProductCreateResponse createProducts(ProductCreateRequest request) {

		// 1. 요청 데이터 꺼내기
		String name = request.getName();
		Integer price = request.getPrice();
		Integer stock = request.getStock();
		String description = request.getDescription();
		String imageUrl = request.getImageUrl();
		ProductStatus status = request.getStatus();
		SaleType saleType = request.getSaleType();

		// 2. 상품 엔티티 생성
		Product product = Product.builder()
			.name(name)
			.price(price)
			.stock(stock)
			.description(description)
			.imageUrl(imageUrl)
			.status(status)
			.saleType(saleType)
			.build();

		// 3. 저장
		Product savedProduct = productRepository.save(product);

		// 4. 결과 반환
		return new ProductCreateResponse(
			savedProduct.getId(),
			savedProduct.getName(),
			savedProduct.getPrice());
	}

	@Transactional
	public PageResponse<ProductDetailResponse> getProducts(String keyword, Pageable pageable) {

		Page<Product> productPage;

		// 1. keyword가 없거나 빈칸이면 삭제되지 않은 상품 페이지 조회
		if (keyword == null || keyword.isBlank()) {
			productPage = productRepository.findAllByDeletedAtIsNull(pageable);
		} else {
			// 1-1 앞 뒤 공백 제거
			String trimmedKeyword = keyword.strip();

			// 1-2 검색 기록 저장(인기 검색어 집계용)
			// TODO: 로그인 연동 후 검색한 회원(user) 저장
			SearchHistory searchHistory = SearchHistory.builder()
				.keyword(trimmedKeyword)
				.build();
			searchHistoryRepository.save(searchHistory);

			// 1-3 상품명에 keyword가 포함된 상품 페이지 조회
			productPage = productRepository.findAllByNameContainingAndDeletedAtIsNull(trimmedKeyword, pageable);
		}

		// 2. 응답 DTO 변환
		List<ProductListResponse> productList = productPage.stream()
			.map(product -> new ProductListResponse(
				product.getId(),
				product.getName(),
				product.getPrice(),
				product.getStock(),
				product.getImageUrl(),
				product.getStatus(),
				product.getSaleType()
			))
			.toList();

		// 3. 페이지 정보와 함께 PageResponse 조립
		Page<ProductListResponse> productListPage = new PageImpl<>(
			productList,
			pageable,
			productPage.getTotalElements()
		);

		// 4. 결과 반환
		return PageResponse.from(productListPage);
	}

	@Transactional
	public ProductUpdateResponse updateProduct(Long productId, ProductUpdateRequest request) {
		// 1. 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 2. 요청 데이터 꺼내기
		String name = request.getName();
		Integer price = request.getPrice();
		Integer stock = request.getStock();
		String description = request.getDescription();
		String imageUrl = request.getImageUrl();
		ProductStatus status = request.getStatus();
		SaleType saleType = request.getSaleType();

		// 3. 상품 수정
		product.update(
			name,
			price,
			stock,
			description,
			imageUrl,
			status,
			saleType
		);

		// 4. 결과 반환
		return new ProductUpdateResponse(product.getId());
	}

	public ProductDetailResponse getProductDetail(Long productId) {
		// 1. 단건 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 2. 응답 DTO 변환
		ProductDetailResponse response = new ProductDetailResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getDescription(),
			product.getImageUrl(),
			product.getStatus(),
			product.getSaleType()
		);

		// 3. 결과 반환
		return response;
	}
}

