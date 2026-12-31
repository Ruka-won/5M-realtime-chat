package com.realtimechat.user.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.product.repository.SearchHistoryRepository;
import com.realtimechat.user.dto.response.UserSearchHistoryResponse;

import lombok.RequiredArgsConstructor;

/**
 * 로그인한 회원의 검색 기록 조회와 삭제를 처리합니다. (삭제는 소프트 삭제)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSearchHistoryService {

	// 최근 검색어로 보여 줄 개수
	private static final int RECENT_KEYWORD_SIZE = 10;

	private final SearchHistoryRepository searchHistoryRepository;

	/**
	 * 로그인한 회원의 최근 검색어를 검색어별로 하나씩, 최근 검색 순으로 10개 조회합니다.
	 * 삭제한 기록은 빼고, 30일이 지난 기록은 자동 삭제되어 보이지 않습니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @return 검색어와 마지막 검색 시간 목록
	 * @throws BusinessException 로그인하지 않은 경우 (A002)
	 */
	public List<UserSearchHistoryResponse> findMySearchHistories(Long userId) {

		// 1. 로그인 회원 확인
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 2. 첫 페이지에서 10개만 가져오기
		PageRequest recentTen = PageRequest.of(0, RECENT_KEYWORD_SIZE);
		return searchHistoryRepository.findRecentKeywords(userId, recentTen);
	}

	/**
	 * 로그인한 회원의 해당 검색어 기록을 모두 소프트 삭제합니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @param keyword 삭제할 검색어
	 * @throws BusinessException 로그인하지 않은 경우 (A002), 검색어가 비어 있는 경우 (G002),
	 *                           삭제할 기록이 없는 경우 (M010)
	 */
	@Transactional
	public void deleteMySearchHistory(Long userId, String keyword) {

		// 1. 로그인 회원 확인
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 2. 검색어 확인
		if (keyword == null || keyword.isBlank()) {
			throw new BusinessException(ErrorCode.INVALID_INPUT);
		}

		// 3. 검색어 앞뒤 공백을 지우고 삭제 표시 (저장할 때도 공백을 지워서 저장함)
		int deletedCount = searchHistoryRepository.softDeleteByUserIdAndKeyword(userId, keyword.strip(),
			LocalDateTime.now());

		// 4. 지울 기록이 없으면 오류
		if (deletedCount == 0) {
			throw new BusinessException(ErrorCode.SEARCH_HISTORY_NOT_FOUND);
		}
	}

	/**
	 * 로그인한 회원의 검색 기록을 모두 소프트 삭제합니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @throws BusinessException 로그인하지 않은 경우 (A002), 삭제할 기록이 없는 경우 (M010)
	 */
	@Transactional
	public void deleteAllMySearchHistories(Long userId) {

		// 1. 로그인 회원 확인
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 2. 이 회원의 검색 기록 전체 삭제 표시
		int deletedCount = searchHistoryRepository.softDeleteAllByUserId(userId, LocalDateTime.now());

		// 3. 지울 기록이 없으면 오류
		if (deletedCount == 0) {
			throw new BusinessException(ErrorCode.SEARCH_HISTORY_NOT_FOUND);
		}
	}
}