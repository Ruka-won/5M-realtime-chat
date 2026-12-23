package com.realtimechat.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.user.dto.request.UserLoginRequest;
import com.realtimechat.user.dto.request.UserSignupRequest;
import com.realtimechat.user.dto.response.UserLoginResponse;
import com.realtimechat.user.dto.response.UserSignupResponse;
import com.realtimechat.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

	private final UserService userService;

	/**
	 * 신규 회원을 등록합니다
	 * @param request 회원가입 요청 정보
	 * @return 가입한 회원의 회원번호를 담은 응답 DTO
	 */
	@PostMapping("/signup")
	public ResponseEntity<ApiResponse<UserSignupResponse>> createUser(@Valid @RequestBody UserSignupRequest request) {
		UserSignupResponse response = userService.createUser(request);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.created("회원가입 성공", response));
	}

	/**
	 * 회원 로그인을 처리합니다
	 * @param request 로그인 요청 정보
	 * @return 액세스 토큰과 관리자 여부 및 권한을 담은 응답 DTO
	 */
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<UserLoginResponse>> loginUser(@Valid @RequestBody UserLoginRequest request) {
		UserLoginResponse response = userService.loginUser(request);
		return ResponseEntity.ok(ApiResponse.ok("로그인 성공", response));
	}
}
