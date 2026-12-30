package com.realtimechat.user.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.product.repository.SearchHistoryRepository;

import lombok.RequiredArgsConstructor;

/**
 * 로그인한 회원의 검색 기록 삭제를 처리합니다. (소프트 삭제)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSearchHistoryService {

	private final SearchHistoryRepository searchHistoryRepository;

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