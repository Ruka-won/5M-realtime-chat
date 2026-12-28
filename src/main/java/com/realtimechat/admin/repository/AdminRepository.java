package com.realtimechat.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;

public interface AdminRepository extends JpaRepository<Admin, Long> {

	/* 해제 되지 않은 해당 역할의 관리자가 있는지 확인(최고 관리자 시드에서 사용)
	 * exists(존재확인), ByRole(Admin.role 필드)
	 * AndDeletedAtIsNull -> deleted_at이 비어 있는 행만 확인
	 */
	boolean existsByRoleAndDeletedAtIsNull(AdminRole role);

	// 회원 ID로 관리자 권한 요청 찾기 (회원당 하나, user_id UK)
	Optional<Admin> findByUserId(Long userId);

	// 관리자 권한 확인
	Optional<Admin> findByUserIdAndDeletedAtIsNull(Long userId);

}
