package com.realtimechat.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.dto.request.AdminStatusUpdateRequest;
import com.realtimechat.admin.dto.response.AdminCreateResponse;
import com.realtimechat.admin.dto.response.AdminStatusUpdateResponse;
import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 권한 요청 · 승인 · 거부 · 해제를 처리합니다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

	private final AdminRepository adminRepository;
	private final UserRepository userRepository;

	/**
	 * 회원이 관리자 권한을 요청하면 승인 대기중(PENDING) 상태로 등록합니다.
	 * 최고 관리자가 승인해야 관리자 권한이 생기고, 그때 관리자 ID를 알려 줍니다.
	 *
	 * @param userId 권한을 요청한 회원 ID
	 * @return 요청한 회원 ID, 승인 상태, 현재 권한
	 */
	@Transactional
	public AdminCreateResponse createAdmin(Long userId) {

		User user = userRepository.findById(userId).orElseThrow();

		Admin admin = Admin.builder()
			.user(user)
			.status(AdminStatus.PENDING)
			.role(AdminRole.USER)
			.build();
		Admin savedAdmin = adminRepository.save(admin);

		return new AdminCreateResponse(
			userId,
			savedAdmin.getStatus(),
			savedAdmin.getRole()
		);
	}

	/**
	 * 최고 관리자가 회원의 관리자 권한 요청을 승인하거나 거부합니다.
	 * 승인하면 상태는 APPROVED, 역할은 ADMIN이 되고 관리자 ID를 알려 줍니다.
	 * 거부하면 상태는 REJECTED가 되고 역할은 USER로 유지됩니다.
	 *
	 * @param userId 권한을 요청한 회원 ID
	 * @param request 바꿀 상태 (APPROVED 또는 REJECTED)
	 * @return 회원 ID, 관리자 ID(승인 시), 상태, 역할
	 */
	@Transactional
	public AdminStatusUpdateResponse updateAdminStatus(Long userId, AdminStatusUpdateRequest request) {
		// 회원 ID로 관리자 권한 요청 찾기
		Admin admin = adminRepository.findByUserId(userId).orElseThrow();

		// TODO: 공통 예외 생기면 PENDING이 아닐 때 예외 처리
		// 요청한 상태에 따라 승인 or 거부
		if (request.getStatus() == AdminStatus.APPROVED) {
			admin.approve();
		} else if (request.getStatus() == AdminStatus.REJECTED) {
			admin.reject();
		}

		// 승인일 때만 관리자 ID를 응답에 담기
		Long adminId = admin.getStatus() == AdminStatus.APPROVED ? admin.getId() : null;

		return new AdminStatusUpdateResponse(
			userId,
			adminId,
			admin.getStatus(),
			admin.getRole()
		);

	}
}
