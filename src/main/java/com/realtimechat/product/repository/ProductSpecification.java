package com.realtimechat.product.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import jakarta.persistence.criteria.Predicate;

/** 상품 조건 검색이다. */
public class ProductSpecification {

	// 생성자 막기
	private ProductSpecification() {
	}

	/**
	 * 관리자 상품 검색 조건을 만든다.
	 *
	 * @param status 상품 상태
	 * @param saleType 특가 구분
	 * @param keyword 검색어
	 * @return 검색 조건
	 */
	public static Specification<Product> adminSearch(ProductStatus status, SaleType saleType, String keyword) {
		return (product, query, cb) -> {
			// 조건 목록
			List<Predicate> conditions = new ArrayList<>();

			// 삭제 상품 제외
			conditions.add(cb.isNull(product.get("deletedAt")));

			// 조건 추가
			if (status != null) {
				conditions.add(cb.equal(product.get("status"), status));
			}
			if (saleType != null) {
				conditions.add(cb.equal(product.get("saleType"), saleType));
			}
			if (keyword != null) {
				conditions.add(cb.like(product.get("name"), "%" + keyword + "%"));
			}

			// AND로 연결
			return cb.and(conditions.toArray(new Predicate[0]));
		};
	}
}