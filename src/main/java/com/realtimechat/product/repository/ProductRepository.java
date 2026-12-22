package com.realtimechat.product.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findAllByDeletedAtIsNullOrderByIdDesc();

	Page<Product> findAllByDeletedAtIsNull(Pageable pageable);
}
