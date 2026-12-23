package com.realtimechat.product.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.product.dto.request.ProductCreateRequest;
import com.realtimechat.product.dto.response.ProductCreateResponse;
import com.realtimechat.product.dto.response.ProductDetailResponse;
import com.realtimechat.product.dto.response.ProductListResponse;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;
import com.realtimechat.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;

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

		// 4. 응답 DTO 반환
		return new ProductCreateResponse(
			savedProduct.getId(),
			savedProduct.getName(),
			savedProduct.getPrice());
	}

	@Transactional(readOnly = true)
	public ProductListResponse getProducts(Pageable pageable) {
		// 1. 삭제되지 않은 상품 페이지 조회
		Page<Product> productPage = productRepository.findAllByDeletedAtIsNull(pageable);

		// 2. Product -> ProductDetailResponse 변환
		List<ProductDetailResponse> productList = productPage.stream()
			.map(product -> new ProductDetailResponse(
				product.getId(),
				product.getName(),
				product.getPrice(),
				product.getStock(),
				product.getStatus(),
				product.getSaleType()
			))
			.toList();

		// 3. 페이지 정보와 함께 ProductListResponse 조립
		return new ProductListResponse(
			productList,
			productPage.getNumber(),
			productPage.getSize(),
			productPage.getTotalElements(),
			productPage.getTotalPages()
		);
	}

	public ProductDetailResponse getProductDetail(Long productId) {
		// 1. 단건 상품 조회 (없으면 RuntimeException 발생)
		Product product = productRepository.findById(productId)
			.orElseThrow(() -> new RuntimeException("상품을 찾을 수 없습니다. id=" + productId));

		// 2. 응답 DTO 변환 (엔티티 필드를 명시적으로 매핑)
		ProductDetailResponse response = new ProductDetailResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getStatus(),
			product.getSaleType()
		);

		// 3. 결과 반환
		return response;
	}
}

