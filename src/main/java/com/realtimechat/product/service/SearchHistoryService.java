package com.realtimechat.product.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.product.repository.SearchHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SearchHistoryService {

	// 검색 기록 보관 기간
	private static final int RETENTION_DAYS = 30;

	private final SearchHistoryRepository searchHistoryRepository;

	/**
	 * 보관 기간이 지난 검색 기록을 삭제합니다
	 * @return 삭제된 검색 기록 건수
	 */
	@Transactional
	public int deleteOldSearchHistories() {
		LocalDateTime cutoff = LocalDateTime.now().minusDays(RETENTION_DAYS);
		return searchHistoryRepository.deleteByCreatedAtBefore(cutoff);
	}
}
