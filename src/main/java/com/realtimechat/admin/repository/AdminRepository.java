package com.realtimechat.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;

public interface AdminRepository extends JpaRepository<Admin, Long> {

	/* 해제 되지 않은 해당 역할의 관리자가 있는지 확인(최고 관리자 시드에서 사용)
	 * exists(존재확인), ByRole(Admin.role 필드)
	 * AndDeletedAtIsNull -> deleted_at이 비어 있는 행만 확인
	 */
	boolean existsByRoleAndDeletedAtIsNull(AdminRole role);
}
