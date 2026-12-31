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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;
	private final SearchHistoryRepository searchHistoryRepository;
	private final AdminRepository adminRepository;
	private final UserRepository userRepository;

	@Transactional
	public ProductCreateResponse createProduct(Long userId, ProductCreateRequest request) {

		// 로그인한 회원으로 관리자 조회
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자나 최고 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 상품 객체 생성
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

		// 상품 정보를 DB에 저장하고 저장된 상품 객체 반환받기
		Product savedProduct = productRepository.save(product);

		// 생성한 상품 정보를 담은 응답 DTO 반환
		return new ProductCreateResponse(
			savedProduct.getId(),
			savedProduct.getName(),
			savedProduct.getPrice()
		);
	}

	// 관리자 상품 목록용 위임 메서드

	/**
	 * 관리자 상품 목록을 조회합니다.
	 * 관리자용 목록 작업 전까지는 회원 상품 목록과 같은 로직을 사용합니다. (회원 없이 검색 기록 저장)
	 *
	 * @param keyword 검색어 (없으면 전체 목록)
	 * @param pageable 페이지 정보
	 * @return 상품 목록 페이지
	 */
	@Transactional
	public PageResponse<ProductListResponse> getAdminProducts(
		String keyword, ProductStatus status, SaleType saleType, Pageable pageable) {

		// 빈 검색어는 null, 아니면 앞뒤 공백 제거
		String trimmedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.strip();

		// 고른 조건으로 상품 조회
		Page<Product> productPage = productRepository.findAll(
			ProductSpecification.adminSearch(status, saleType, trimmedKeyword), pageable);

		// 상품 목록을 응답 DTO 페이지로 변환
		Page<ProductListResponse> productListPage = productPage.map(product -> new ProductListResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getImageUrl(),
			product.getStatus(),
			product.getSaleType()
		));

		// 공통 페이지 응답 DTO 반환
		return PageResponse.from(productListPage);
	}

	@Transactional
	public PageResponse<ProductListResponse> getProducts(Long userId, String keyword, Pageable pageable) {
		Page<Product> productPage;

		// 검색어 유무에 따라 삭제되지 않은 상품 목록 조회
		if (keyword == null || keyword.isBlank()) {
			productPage = productRepository.findAllByDeletedAtIsNull(pageable);
		} else {
			// 검색어 앞뒤 공백 제거
			String trimmedKeyword = keyword.strip();

			// 로그인한 회원이면 회원 찾기 (손님이거나 탈퇴한 회원이면 null)
			User user = null;
			if (userId != null) {
				user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
			}

			// 인기 검색어 집계와 내 검색 기록을 위해 검색 기록 저장
			SearchHistory searchHistory = SearchHistory.builder()
				.user(user)
				.keyword(trimmedKeyword)
				.build();
			searchHistoryRepository.save(searchHistory);

			// 상품명에 검색어가 포함된 상품 목록 조회
			productPage = productRepository.findAllByNameContainingAndDeletedAtIsNull(trimmedKeyword, pageable);
		}

		// 상품 목록을 응답 DTO 페이지로 변환
		Page<ProductListResponse> productListPage = productPage.map(product -> new ProductListResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getImageUrl(),
			product.getStatus(),
			product.getSaleType()
		));

		// 공통 페이지 응답 DTO 반환
		return PageResponse.from(productListPage);
	}

	@Transactional
	public ProductUpdateResponse updateProduct(Long userId, Long productId, ProductUpdateRequest request) {

		// 로그인한 회원으로 관리자 조회
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자나 최고 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 상품번호로 삭제되지 않은 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 요청 정보로 상품 정보 수정
		product.update(
			request.getName(),
			request.getPrice(),
			request.getStock(),
			request.getDescription(),
			request.getImageUrl(),
			request.getStatus(),
			request.getSaleType()
		);

		// 수정한 상품번호를 담은 응답 DTO 반환
		return new ProductUpdateResponse(product.getId());
	}

	@Transactional
	public void deleteProduct(Long userId, Long productId) {

		// 로그인한 회원으로 관리자 조회
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자나 최고 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 상품번호로 삭제되지 않은 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 상품 삭제
		product.softDelete();
	}

	public ProductDetailResponse getProductDetail(Long productId) {
		// 상품번호로 삭제되지 않은 상품 조회
		Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

		// 상품 정보를 담은 응답 DTO 반환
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
