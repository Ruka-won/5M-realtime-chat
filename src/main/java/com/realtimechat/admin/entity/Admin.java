package com.realtimechat.admin.entity;

import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.common.entity.BaseEntity;
import com.realtimechat.user.entity.User;
import com.realtimechat.admin.enums.AdminRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "admins")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", unique = true)
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private AdminStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private AdminRole role;

	// 거부 사유 (거부할 때 저장, 승인하면 지움, 다시 요청해도 유지)
	@Column(length = 255)
	private String rejectReason;

	@Builder
	private Admin(User user, AdminStatus status, AdminRole role) {
		this.user = user;
		this.status = status;
		this.role = role;
	}

	/**
	 * 관리자 권한 요청을 승인합니다. 상태는 APPROVED, 역할은 ADMIN이 되고 거부 사유는 지웁니다.
	 */
	public void approve() {
		this.status = AdminStatus.APPROVED;
		this.role = AdminRole.ADMIN;
		this.rejectReason = null;
	}

	/**
	 * 관리자 권한 요청을 거부합니다. 상태는 REJECTED가 되고 역할은 USER로 유지되며 거부 사유를 저장합니다.
	 *
	 * @param rejectReason 거부 사유
	 */
	public void reject(String rejectReason) {
		this.status = AdminStatus.REJECTED;
		this.rejectReason = rejectReason;
	}

	/**
	 * 거부된 회원이 관리자 권한을 다시 요청합니다. 상태는 PENDING이 되고 거부 사유는 유지됩니다.
	 */
	public void reRequest() {
		this.status = AdminStatus.PENDING;
	}

	/**
	 * 관리자 권한을 해제합니다. 상태는 RELEASED, 역할은 USER가 되고 소프트 삭제됩니다.
	 * 해제된 회원은 다시 관리자 권한을 요청할 수 없습니다.
	 */
	public void release() {
		this.status = AdminStatus.RELEASED;
		this.role = AdminRole.USER;
		softDelete();
	}

}
