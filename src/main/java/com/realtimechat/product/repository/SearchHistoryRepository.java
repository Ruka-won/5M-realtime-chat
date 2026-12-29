package com.realtimechat.product.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.realtimechat.product.entity.SearchHistory;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

	/**
	 * 검색어별 검색 횟수가 많은 순으로 검색어를 조회
	 * 검색 횟수가 같으면 검색어 가나다순으로 정렬
	 *
	 * @param pageable 가져올 개수 (상위 N개)
	 * @return 검색어 목록
	 */
	@Query("SELECT s.keyword FROM SearchHistory s "
		+ "GROUP BY s.keyword "
		+ "ORDER BY COUNT(s.keyword) DESC, s.keyword ASC")
	List<String> findPopularKeywords(Pageable pageable);

	/**
	 * 기준 시간보다 오래된 검색 기록을 삭제
	 * @param cutoff 검색 기록 삭제 기준 시간
	 * @return 삭제된 검색 기록 건수
	 */
	int deleteByCreatedAtBefore(LocalDateTime cutoff);
}
