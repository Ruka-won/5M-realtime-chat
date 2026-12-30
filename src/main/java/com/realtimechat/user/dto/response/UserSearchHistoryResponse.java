package com.realtimechat.user.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 내 검색 기록 응답 (검색어별로 하나, 마지막으로 검색한 시간)
 */
@Getter
@RequiredArgsConstructor
public class UserSearchHistoryResponse {

	private final String keyword;
	private final LocalDateTime searchedAt;
}
