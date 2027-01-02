package com.realtimechat.product.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.product.dto.request.ProductCreateRequest;
import com.realtimechat.product.dto.request.ProductUpdateRequest;
import com.realtimechat.product.dto.response.ProductCreateResponse;
import com.realtimechat.product.dto.response.ProductDetailResponse;
import com.realtimechat.product.dto.response.ProductListResponse;
import com.realtimechat.product.dto.response.ProductUpdateResponse;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.entity.SearchHistory;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;
import com.realtimechat.product.repository.ProductRepository;
import com.realtimechat.product.repository.ProductSpecification;
import com.realtimechat.product.repository.SearchHistoryRepository;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/** 상품 등록·조회·수정·삭제 서비스이다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;
	private final SearchHistoryRepository searchHistoryRepository;
	private final AdminRepository adminRepository;
	private final UserRepository userRepository;

	/**
	 * 상품을 등록한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param request 상품 등록 요청
	 * @return 상품 등록 응답
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN
	 */
	@Transactional
	public ProductCreateResponse createProduct(Long userId, ProductCreateRequest request) {

		// 관리자 찾기
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 상품 만들기
		Product product = Product.builder()
			.admin(admin)
			.name(request.getName())
			.price(request.getPrice())
			.stock(request.getStock())
			.description(request.getDescription())
			.imageUrl(request.getImageUrl())
			.status(request.getStatus())
			.saleType(request.getSaleType())
			.build();

		// 저장
		Product savedProduct = productRepository.save(product);

		// 반환
		return new ProductCreateResponse(
			savedProduct.getId(),
			savedProduct.getName(),
			savedProduct.getPrice()
		);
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
	@Transactional
	public PageResponse<ProductListResponse> getAdminProducts(
		String keyword, ProductStatus status, SaleType saleType, Pageable pageable) {

		// 검색어 정리
		String trimmedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.strip();

		// 상품 찾기
		Page<Product> productPage = productRepository.findAll(
			ProductSpecification.adminSearch(status, saleType, trimmedKeyword), pageable);

		// 응답으로 바꾸기
		Page<ProductListResponse> productListPage = productPage.map(product -> new ProductListResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getImageUrl(),
			product.getStatus(),
			product.getSaleType()
		));

		// 반환
		return PageResponse.from(productListPage);
	}

	/**
	 * 상품 목록을 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param keyword 검색어
	 * @param pageable 페이지 정보
	 * @return 상품 목록 응답
	 */
	@Transactional
	public PageResponse<ProductListResponse> getProducts(Long userId, String keyword, Pageable pageable) {
		Page<Product> productPage;

		// 검색어 있는지 확인
		if (keyword == null || keyword.isBlank()) {
			productPage = productRepository.findAllByDeletedAtIsNull(pageable);
		} else {
			// 검색어 정리
			String trimmedKeyword = keyword.strip();

			// 회원 찾기
			User user = null;
			if (userId != null) {
				user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
			}

			// 검색 기록 저장
			SearchHistory searchHistory = SearchHistory.builder()
				.user(user)
				.keyword(trimmedKeyword)
				.build();
			searchHistoryRepository.save(searchHistory);

			// 상품 찾기
			productPage = productRepository.findAllByNameContainingAndDeletedAtIsNull(trimmedKeyword, pageable);
		}

		// 응답으로 바꾸기
		Page<ProductListResponse> productListPage = productPage.map(product -> new ProductListResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getImageUrl(),
			product.getStatus(),
			product.getSaleType()
		));

		// 반환
		return PageResponse.from(productListPage);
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
	@Transactional
	public ProductUpdateResponse updateProduct(Long userId, Long productId, ProductUpdateRequest request) {

		// 관리자 찾기
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 상품 찾기
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 수정
		product.update(
			request.getName(),
			request.getPrice(),
			request.getStock(),
			request.getDescription(),
			request.getImageUrl(),
			request.getStatus(),
			request.getSaleType()
		);

		// 반환
		return new ProductUpdateResponse(product.getId());
	}

	/**
	 * 상품을 삭제한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param productId 상품 ID
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN, 상품이 없으면 PRODUCT_NOT_FOUND
	 */
	@Transactional
	public void deleteProduct(Long userId, Long productId) {

		// 관리자 찾기
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 상품 찾기
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 삭제
		product.softDelete();
	}

	/**
	 * 상품 상세를 조회한다.
	 *
	 * @param productId 상품 ID
	 * @return 상품 상세 응답
	 * @throws BusinessException 상품이 없으면 PRODUCT_NOT_FOUND
	 */
	public ProductDetailResponse getProductDetail(Long productId) {
		// 상품 찾기
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 반환
		return new ProductDetailResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getDescription(),
			product.getImageUrl(),
			product.getStatus(),
			product.getSaleType()
		);
	}
}