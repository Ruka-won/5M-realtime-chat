package com.realtimechat.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.admin.dto.request.AdminStatusUpdateRequest;
import com.realtimechat.admin.dto.response.AdminCreateResponse;
import com.realtimechat.admin.dto.response.AdminStatusUpdateResponse;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.service.AdminService;
import com.realtimechat.common.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 권한 요청 · 승인 · 거부 · 해제 API입니다.
 */
@RestController
@RequiredArgsConstructor
public class AdminController {

	private final AdminService adminService;

	/**
	 * 로그인한 회원이 관리자 권한을 요청합니다. 승인 대기중(PENDING)으로 등록됩니다.
	 * 거부(REJECTED)된 회원은 다시 요청할 수 있습니다.
	 *
	 * @param userId 로그인한 회원 ID (토큰에서 꺼냄)
	 * @return 201과 요청한 회원 ID, 승인 상태, 현재 권한
	 */
	@PostMapping("/users/me/admin-request")
	public ResponseEntity<ApiResponse<AdminCreateResponse>> createAdmin(@AuthenticationPrincipal Long userId) {
		AdminCreateResponse response = adminService.createAdmin(userId);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
	}

	/**
	 * 회원의 관리자 권한 요청을 승인 또는 거부합니다.
	 *
	 * @param approverId 승인 · 거부를 처리하는 회원 ID (토큰에서 꺼냄, 최고 관리자인지 확인에 사용)
	 * @param userId 관리자 권한을 요청한 대상 회원 ID
	 * @param request 바꿀 상태 (APPROVED 또는 REJECTED)와 거부 사유 (거부할 때 필수)
	 * @return 200 OK와 승인 또는 거부 결과
	 */
	@PatchMapping("/admin/users/{userId}/admin-status")
	public ResponseEntity<ApiResponse<AdminStatusUpdateResponse>> updateAdminStatus(
		@AuthenticationPrincipal Long approverId,
		@PathVariable Long userId,
		@Valid @RequestBody AdminStatusUpdateRequest request) {
		AdminStatusUpdateResponse response = adminService.updateAdminStatus(approverId, userId, request);

		// 승인 또는 거부에 따라 처리 결과 메세지 선택
		String message = response.getStatus() == AdminStatus.APPROVED
			? "권한이 승인되었습니다." : "권한 요청이 거부되었습니다.";
		return ResponseEntity.ok(ApiResponse.ok(message, response));
	}

	/**
	 * 최고 관리자가 승인된 관리자의 권한을 해제합니다.
	 *
	 * @param userId 권한을 해제할 관리자의 회원 ID
	 * @return 200과 해제 완료 메시지
	 */
	@DeleteMapping("/admin/users/{userId}/admin")
	public ResponseEntity<ApiResponse<Void>> releaseAdmin(@PathVariable Long userId) {
		adminService.releaseAdmin(userId);
		return ResponseEntity.ok(ApiResponse.okMessage("관리자 권한이 해제되었습니다."));
	}
}
