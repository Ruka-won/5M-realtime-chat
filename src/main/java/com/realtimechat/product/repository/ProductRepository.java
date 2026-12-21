package com.realtimechat.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
