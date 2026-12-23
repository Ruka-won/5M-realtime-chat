package com.realtimechat.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findAllByDeletedAtIsNullOrderByIdDesc();

	Page<Product> findAllByDeletedAtIsNull(Pageable pageable);

	// 삭제 상품 제외 단건 조회
	Optional<Product> findByIdAndDeletedAtIsNull(Long id);

	// 상품명에 keyword가 포함된, 삭제되지 않은 상품을 페이지 조회 (상품 검색 시 사용)
	Page<Product> findAllByNameContainingAndDeletedAtIsNull(String keyword, Pageable pageable);
}
