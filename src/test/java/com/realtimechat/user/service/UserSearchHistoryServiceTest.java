package com.realtimechat.user.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.product.repository.SearchHistoryRepository;

@ExtendWith(MockitoExtension.class)
class UserSearchHistoryServiceTest {

	// 가짜 Repository (DB 없이 원하는 결과를 돌려줌)
	@Mock
	private SearchHistoryRepository searchHistoryRepository;

	// 가짜 Repository를 넣어서 만든 진짜 서비스
	@InjectMocks
	private UserSearchHistoryService userSearchHistoryService;

	// ===== 검색 기록 하나 삭제 =====

	@Test
	@DisplayName("로그인하지 않으면 하나 삭제 시 A002")
	void deleteMySearchHistory_notLogin() {
		assertThatThrownBy(() -> userSearchHistoryService.deleteMySearchHistory(null, "딸기"))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.UNAUTHORIZED);
	}

	@Test
	@DisplayName("검색어가 빈칸이면 G002")
	void deleteMySearchHistory_blankKeyword() {
		assertThatThrownBy(() -> userSearchHistoryService.deleteMySearchHistory(1L, "  "))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.INVALID_INPUT);
	}

	@Test
	@DisplayName("검색어 앞뒤 공백을 지우고 삭제한다")
	void deleteMySearchHistory_success() {
		given(searchHistoryRepository.softDeleteByUserIdAndKeyword(eq(1L), eq("딸기"), any())).willReturn(2);

		userSearchHistoryService.deleteMySearchHistory(1L, " 딸기 ");

		then(searchHistoryRepository).should().softDeleteByUserIdAndKeyword(eq(1L), eq("딸기"), any());
	}

	@Test
	@DisplayName("지울 기록이 없으면 하나 삭제 시 M010")
	void deleteMySearchHistory_notFound() {
		given(searchHistoryRepository.softDeleteByUserIdAndKeyword(eq(1L), eq("없는단어"), any())).willReturn(0);

		assertThatThrownBy(() -> userSearchHistoryService.deleteMySearchHistory(1L, "없는단어"))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.SEARCH_HISTORY_NOT_FOUND);
	}

	// ===== 검색 기록 전체 삭제 =====

	@Test
	@DisplayName("로그인하지 않으면 전체 삭제 시 A002")
	void deleteAllMySearchHistories_notLogin() {
		assertThatThrownBy(() -> userSearchHistoryService.deleteAllMySearchHistories(null))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.UNAUTHORIZED);
	}

	@Test
	@DisplayName("전체 삭제하면 이 회원의 기록에 삭제 표시를 한다")
	void deleteAllMySearchHistories_success() {
		given(searchHistoryRepository.softDeleteAllByUserId(eq(1L), any())).willReturn(3);

		userSearchHistoryService.deleteAllMySearchHistories(1L);

		then(searchHistoryRepository).should().softDeleteAllByUserId(eq(1L), any());
	}

	@Test
	@DisplayName("지울 기록이 없으면 전체 삭제 시 M010")
	void deleteAllMySearchHistories_notFound() {
		given(searchHistoryRepository.softDeleteAllByUserId(eq(1L), any())).willReturn(0);

		assertThatThrownBy(() -> userSearchHistoryService.deleteAllMySearchHistories(1L))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.SEARCH_HISTORY_NOT_FOUND);
	}
}