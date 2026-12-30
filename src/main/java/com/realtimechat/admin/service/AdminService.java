package com.realtimechat.admin.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.dto.request.AdminStatusUpdateRequest;
import com.realtimechat.admin.dto.response.AdminCreateResponse;
import com.realtimechat.admin.dto.response.AdminStatusUpdateResponse;
import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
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
	 * 로그인한 회원이 관리자 권한을 요청하면 승인 대기중(PENDING) 상태로 등록합니다.
	 * 거부(REJECTED)된 회원은 다시 요청할 수 있고, 이때 승인 대기중(PENDING)으로 바뀌며 거부 사유는 유지됩니다.
	 * 관리자 권한이 해제된 회원은 다시 요청할 수 없습니다.
	 * 최고 관리자가 승인해야 관리자 권한이 생기고, 그때 관리자 ID를 알려 줍니다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @return 요청한 회원 ID, 승인 상태, 현재 권한
	 * @throws BusinessException 로그인 회원이 없거나 탈퇴한 경우 (A002),
	 *                           승인 대기 중이거나 이미 관리자인 경우 (M001),
	 *                           관리자 권한이 해제된 회원인 경우 (M008)
	 */
	@Transactional
	public AdminCreateResponse createAdmin(Long userId) {

		// 1. 로그인 회원 확인
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}
		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 2. 이미 관리자 권한을 요청한 회원인지 확인 (해제된 요청 포함)
		Optional<Admin> optionalAdmin = adminRepository.findByUserId(userId);
		if (optionalAdmin.isPresent()) {
			Admin admin = optionalAdmin.get();

			// 2-1. 관리자 권한이 해제된 회원은 다시 요청 불가
			if (admin.isDeleted()) {
				throw new BusinessException(ErrorCode.RELEASED_ADMIN_REQUEST);
			}

			// 2-2. 거부된 회원은 다시 요청 (PENDING으로 변경)
			if (admin.getStatus() == AdminStatus.REJECTED) {
				admin.reRequest();
				return new AdminCreateResponse(userId, admin.getStatus(), admin.getRole());
			}

			// 2-3. 승인 대기 중이거나 이미 관리자면 요청 불가
			throw new BusinessException(ErrorCode.DUPLICATE_ADMIN_REQUEST);
		}

		// 3. 처음 요청 -> 승인대기(PENDING), 일단 회원(USER)로 저장
		Admin admin = Admin.builder()
			.user(user)
			.status(AdminStatus.PENDING)
			.role(AdminRole.USER)
			.build();
		Admin savedAdmin = adminRepository.save(admin);

		// 4. 결과 반환
		return new AdminCreateResponse(
			userId,
			savedAdmin.getStatus(),
			savedAdmin.getRole()
		);
	}

	/**
	 * 회원의 관리자 권한 요청을 승인하거나 거부합니다.
	 * 승인 대기(PENDING) 또는 거부(REJECTED) 상태의 요청만 처리합니다.
	 * 승인하면 상태는 APPROVED, 역할은 ADMIN이 되고 관리자 ID를 알려 주며, 거부 사유는 지웁니다.
	 * 거부하면 상태는 REJECTED가 되고 역할은 USER로 유지되며, 거부 사유를 저장합니다.
	 *
	 * @param approverId 승인 및 거부를 처리하는 회원 ID (토큰에서 꺼냄)
	 * @param userId 관리자 권한을 요청한 대상 회원 ID
	 * @param request 바꿀 상태 (APPROVED 또는 REJECTED)와 거부 사유 (거부할 때 필수)
	 * @return 회원 ID, 관리자 ID(승인 시), 상태, 역할
	 * @throws BusinessException 로그인 회원이 없는 경우 (A002), 권한 요청이 없거나 해제된 경우 (M002),
	 *                           이미 관리자인 경우 (M003), 승인 또는 거부가 아닌 값인 경우 (M004),
	 *                           거부 사유가 없는 경우 (M005)
	 */
	@Transactional
	public AdminStatusUpdateResponse updateAdminStatus(Long approverId, Long userId, AdminStatusUpdateRequest request) {

		// 1. 로그인 회원 확인
		if (approverId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 최고 관리자(SUPER_ADMIN) 확인은 SecurityConfig에서 처리

		// 2. 대상 회원의 관리자 권한 요청 찾기 (해제된 요청 제외)
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_REQUEST_NOT_FOUND));

		// 3. 이미 관리자(APPROVED)면 처리 불가 (해제는 관리자 해제 API)
		if (admin.getStatus() == AdminStatus.APPROVED) {
			throw new BusinessException(ErrorCode.ADMIN_REQUEST_ALREADY_PROCESSED);
		}

		// 4. 승인 또는 거부만 가능 (요청 값이 없거나, PENDING, RELEASED면 오류)
		if (request.getStatus() != AdminStatus.APPROVED && request.getStatus() != AdminStatus.REJECTED) {
			throw new BusinessException(ErrorCode.INVALID_ADMIN_STATUS);
		}

		// 4-1. 승인
		if (request.getStatus() == AdminStatus.APPROVED) {
			admin.approve();
		}
		// 4-2. 거부
		if (request.getStatus() == AdminStatus.REJECTED) {
			// 거부 사유 필수
			if (request.getReason() == null || request.getReason().isBlank()) {
				throw new BusinessException(ErrorCode.REJECT_REASON_REQUIRED);
			}
			admin.reject(request.getReason().strip());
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

	/**
	 * 승인된 관리자의 권한을 해제합니다. 최고 관리자인지는 SecurityConfig에서 확인합니다.
	 * 역할은 USER로 돌아가고 admins 행은 소프트 삭제되며, 해제된 회원은 다시 요청할 수 없습니다.
	 *
	 * @param userId 권한을 해제할 관리자의 회원 ID
	 * @throws BusinessException 관리자가 아니거나 이미 해제된 경우 (M006), 해제 대상이 최고 관리자인 경우 (M007)
	 */
	@Transactional
	public void releaseAdmin(Long userId) {

		// 1. 해제되지 않은 관리자 정보 찾기
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.NOT_ADMIN));

		// 2. 승인된 관리자(APPROVED)만 해제 가능(승인 대기, 거부 상태는 관리자가 아님)
		if (admin.getStatus() != AdminStatus.APPROVED) {
			throw new BusinessException(ErrorCode.NOT_ADMIN);
		}

		// 3. 해제 대상이 최고 관리자면 해제 불가
		if (admin.getRole() == AdminRole.SUPER_ADMIN) {
			throw new BusinessException(ErrorCode.CANNOT_RELEASE_SUPER_ADMIN);
		}

		// 4. 관리자 해제 (역할 USER로 변경, 소프트 삭제)
		admin.release();
	}
}
