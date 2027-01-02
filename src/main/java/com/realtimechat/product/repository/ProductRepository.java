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

/** 상품 리포지토리이다. */
public interface ProductRepository extends JpaRepository<Product, Long>,
	JpaSpecificationExecutor<Product> {

	/**
	 * 삭제되지 않은 상품 목록을 조회한다.
	 *
	 * @param pageable 페이지 정보
	 * @return 상품 목록
	 */
	Page<Product> findAllByDeletedAtIsNull(Pageable pageable);

	/**
	 * 삭제되지 않은 상품을 단건 조회한다.
	 *
	 * @param id 상품 ID
	 * @return 상품
	 */
	Optional<Product> findByIdAndDeletedAtIsNull(Long id);

	/**
	 * 삭제되지 않은 상품을 상품명으로 검색한다.
	 *
	 * @param keyword 검색어
	 * @param pageable 페이지 정보
	 * @return 상품 목록
	 */
	Page<Product> findAllByNameContainingAndDeletedAtIsNull(String keyword, Pageable pageable);

	/**
	 * 삭제되지 않은 상품을 락을 걸고 조회한다.
	 *
	 * @param id 상품 ID
	 * @return 상품
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Product p where p.id = :id and p.deletedAt is null")
	Optional<Product> findByIdForUpdate(@Param("id") Long id);
}