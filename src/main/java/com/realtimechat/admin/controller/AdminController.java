package com.realtimechat.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.admin.dto.response.AdminCreateResponse;
import com.realtimechat.admin.service.AdminService;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 권한 요청 · 승인 · 거부 · 해제 API입니다.
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

	private final AdminService adminService;

	/**
	 * 관리자 권한을 요청합니다. 승인 대기중(PENDING)으로 등록됩니다.
	 *
	 * @param userId 권한을 요청한 회원 ID
	 * @return 201과 요청한 회원 ID, 승인 상태, 현재 권한
	 */
	@PostMapping("/users/{userId}/admin")
	public ResponseEntity<AdminCreateResponse> createAdmin(@PathVariable Long userId) {
		return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createAdmin(userId));
	}
}
