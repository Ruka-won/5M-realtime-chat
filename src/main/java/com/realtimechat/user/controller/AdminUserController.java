package com.realtimechat.user.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.user.dto.response.UserListResponse;
import com.realtimechat.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminUserController {

	private final UserService userService;

	/**
	 * 검색 조건과 페이징 정보를 이용하여 회원 목록을 조회합니다
	 * @param keyword 이름 또는 이메일 검색어
	 * @param pageable 페이징 정보
	 * @return 회원 목록과 페이징 정보를 담은 응답
	 */
	@GetMapping("/users")
	public ResponseEntity<ApiResponse<PageResponse<UserListResponse>>> findUserList(
		@RequestParam(required = false) String keyword,
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {

		// 서비스 호출로 회원 목록 조회
		PageResponse<UserListResponse> response = userService.findUserList(keyword, pageable);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
