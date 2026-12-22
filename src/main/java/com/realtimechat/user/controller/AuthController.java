package com.realtimechat.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.user.dto.request.UserSignupRequest;
import com.realtimechat.user.dto.response.UserSignupResponse;
import com.realtimechat.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

	private final UserService userService;

	@PostMapping("/signup")
	public ResponseEntity<UserSignupResponse> createUser(@Valid @RequestBody UserSignupRequest request) {
		UserSignupResponse response = userService.createUser(request);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(response);
	}
}
