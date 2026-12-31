package com.realtimechat.product.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;

import jakarta.persistence.criteria.Predicate;

public class ProductSpecification {

	// 객체로 만들지 않고 메서드만 쓰는 클래스
	private ProductSpecification() {
	}

	// 관리자가 고른 조건만 담은 조회 조건 생성
	public static Specification<Product> adminSearch(ProductStatus status, SaleType saleType, String keyword) {
		return (product, query, cb) -> {
			// 조건을 담는 바구니
			List<Predicate> conditions = new ArrayList<>();

			// 삭제된 상품은 항상 제외
			conditions.add(cb.isNull(product.get("deletedAt")));

			// 고른 조건만 추가
			if (status != null) {
				conditions.add(cb.equal(product.get("status"), status));
			}
			if (saleType != null) {
				conditions.add(cb.equal(product.get("saleType"), saleType));
			}
			if (keyword != null) {
				conditions.add(cb.like(product.get("name"), "%" + keyword + "%"));
			}

			// 담긴 조건을 모두 AND로 연결
			return cb.and(conditions.toArray(new Predicate[0]));
		};
	}
}