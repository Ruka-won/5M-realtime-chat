package com.realtimechat.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.dto.response.AdminCreateResponse;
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
}
