package com.realtimechat.product.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.product.entity.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long>,
	JpaSpecificationExecutor<Product> {

	Page<Product> findAllByDeletedAtIsNull(Pageable pageable);

	// 삭제 상품 제외 단건 조회
	Optional<Product> findByIdAndDeletedAtIsNull(Long id);

	// 상품명에 keyword가 포함된, 삭제되지 않은 상품을 페이지 조회 (상품 검색 시 사용)
	Page<Product> findAllByNameContainingAndDeletedAtIsNull(String keyword, Pageable pageable);

	// 주문 동시성 제어 조회
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Product p where p.id = :id and p.deletedAt is null")
	Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
