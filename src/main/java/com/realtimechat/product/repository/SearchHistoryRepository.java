package com.realtimechat.product.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.product.entity.SearchHistory;
import com.realtimechat.user.dto.response.UserSearchHistoryResponse;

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

	/**
	 * 회원의 특정 검색어 기록을 모두 소프트 삭제합니다. (이미 삭제된 기록 제외)
	 *
	 * @param userId 회원 ID
	 * @param keyword 삭제할 검색어
	 * @param now 삭제 시간
	 * @return 삭제 표시한 기록 수
	 */
	@Modifying(clearAutomatically = true)
	@Query("UPDATE SearchHistory s SET s.deletedAt = :now "
		+ "WHERE s.user.id = :userId AND s.keyword = :keyword AND s.deletedAt IS NULL")
	int softDeleteByUserIdAndKeyword(
		@Param("userId") Long userId,
		@Param("keyword") String keyword,
		@Param("now") LocalDateTime now
	);

	/**
	 * 회원의 검색 기록을 모두 소프트 삭제합니다. (이미 삭제된 기록 제외)
	 *
	 * @param userId 회원 ID
	 * @param now 삭제 시간
	 * @return 삭제 표시한 기록 수
	 */
	@Modifying(clearAutomatically = true)
	@Query("UPDATE SearchHistory s SET s.deletedAt = :now "
		+ "WHERE s.user.id = :userId AND s.deletedAt IS NULL")
	int softDeleteAllByUserId(
		@Param("userId") Long userId,
		@Param("now") LocalDateTime now
	);

	/**
	 * 회원의 검색어를 검색어별로 묶어 마지막으로 검색한 시간이 최근인 순으로 조회합니다. (삭제된 기록 제외)
	 *
	 * @param userId 회원 ID
	 * @param pageable 가져올 개수 (첫 페이지, 10개)
	 * @return 검색어와 마지막 검색 시간 목록
	 */
	@Query("SELECT new com.realtimechat.user.dto.response.UserSearchHistoryResponse(s.keyword, MAX(s.createdAt)) "
		+ "FROM SearchHistory s "
		+ "WHERE s.user.id = :userId AND s.deletedAt IS NULL "
		+ "GROUP BY s.keyword "
		+ "ORDER BY MAX(s.createdAt) DESC")
	List<UserSearchHistoryResponse> findRecentKeywords(@Param("userId") Long userId, Pageable pageable);
}
