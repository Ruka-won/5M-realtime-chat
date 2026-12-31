package com.realtimechat.user.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.user.dto.response.UserSearchHistoryResponse;
import com.realtimechat.user.service.UserSearchHistoryService;

import lombok.RequiredArgsConstructor;

/**
 * 로그인한 회원의 검색 기록 조회와 삭제 API입니다.
 */
@RestController
@RequiredArgsConstructor
public class UserSearchHistoryController {

	private final UserSearchHistoryService userSearchHistoryService;

	/**
	 * 로그인한 회원의 해당 검색어 기록을 삭제합니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @param keyword 삭제할 검색어
	 * @return 200과 삭제 완료 메시지
	 */
	@DeleteMapping("/users/me/search-histories")
	public ResponseEntity<ApiResponse<Void>> deleteMySearchHistory(
		@AuthenticationPrincipal Long userId,
		@RequestParam String keyword
	) {
		userSearchHistoryService.deleteMySearchHistory(userId, keyword);
		return ResponseEntity.ok(ApiResponse.okMessage("검색 기록이 삭제되었습니다."));
	}

	/**
	 * 로그인한 회원의 검색 기록을 모두 삭제합니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @return 200과 삭제 완료 메시지
	 */
	@DeleteMapping("/users/me/search-histories/all")
	public ResponseEntity<ApiResponse<Void>> deleteAllMySearchHistories(
		@AuthenticationPrincipal Long userId
	) {
		userSearchHistoryService.deleteAllMySearchHistories(userId);
		return ResponseEntity.ok(ApiResponse.okMessage("검색 기록이 모두 삭제되었습니다."));
	}

	/**
	 * 로그인한 회원의 최근 검색어 10개를 조회합니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @return 200과 검색어, 마지막 검색 시간 목록
	 */
	@GetMapping("/users/me/search-histories")
	public ResponseEntity<ApiResponse<List<UserSearchHistoryResponse>>> getMySearchHistories(
		@AuthenticationPrincipal Long userId
	) {
		List<UserSearchHistoryResponse> response = userSearchHistoryService.findMySearchHistories(userId);
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}