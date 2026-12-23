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

	@Builder
	private Admin(User user, AdminStatus status, AdminRole role) {
		this.user = user;
		this.status = status;
		this.role = role;
	}

	/**
	 * 관리자 권한 요청을 승인합니다. 상태는 APPROVED, 역할은 ADMIN이 됩니다.
	 */
	public void approve() {
		this.status = AdminStatus.APPROVED;
		this.role = AdminRole.ADMIN;
	}

	/**
	 * 관리자 권한 요청을 거부합니다. 상태는 REJECTED가 되고 역할은 USER로 유지됩니다.
	 */
	public void reject() {
		this.status = AdminStatus.REJECTED;
	}
}
