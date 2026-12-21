package com.realtimechat.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.product.entity.SearchHistory;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
}
