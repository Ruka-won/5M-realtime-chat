package com.realtimechat.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.admin.dto.request.AdminStatusUpdateRequest;
import com.realtimechat.admin.dto.response.AdminCreateResponse;
import com.realtimechat.admin.dto.response.AdminStatusUpdateResponse;
import com.realtimechat.admin.service.AdminService;
import com.realtimechat.common.response.ApiResponse;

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
	public ResponseEntity<ApiResponse<AdminCreateResponse>> createAdmin(@PathVariable Long userId) {
		AdminCreateResponse response = adminService.createAdmin(userId);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
	}

	/**
	 * 회원의 관리자 권한 요청을 승인 및 거부
	 *
	 * @param userId 권한을 요청한 회원 ID
	 * @param request 바꿀 상태 (APPROVED or REJECTED)
	 * @return 200 OK와 승인 or 거부 결과 여부
	 */
	@PatchMapping("/users/{userId}/admin-status")
	public ResponseEntity<ApiResponse<AdminStatusUpdateResponse>> updateAdminStatus(@PathVariable Long userId, @RequestBody
	AdminStatusUpdateRequest request) {
		AdminStatusUpdateResponse response = adminService.updateAdminStatus(userId, request);
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
