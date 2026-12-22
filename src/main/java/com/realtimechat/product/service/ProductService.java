package com.realtimechat.product.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.product.dto.request.ProductCreateRequest;
import com.realtimechat.product.dto.response.ProductCreateResponse;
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
	public ProductCreateResponse create(ProductCreateRequest request){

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
		return new ProductCreateResponse(savedProduct.getId());
	}
}
