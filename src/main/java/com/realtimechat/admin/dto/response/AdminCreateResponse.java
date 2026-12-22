package com.realtimechat.admin.dto.response;

import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 권한 요청 응답입니다. 승인 전이라 관리자 ID는 없습니다.
 */

@Getter
@RequiredArgsConstructor
public class AdminCreateResponse {

	private final Long userId;
	private final AdminStatus status;
	private final AdminRole role;
}
