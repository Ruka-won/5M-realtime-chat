package com.realtimechat.user.dto.response;

import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class UserListResponse {

	private final Long userId;
	private final String name;
	private final String email;
	private final Long adminId;
	private final AdminStatus adminStatus;
	private final AdminRole role;
}
