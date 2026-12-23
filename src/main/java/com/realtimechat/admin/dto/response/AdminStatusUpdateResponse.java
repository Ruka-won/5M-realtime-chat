package com.realtimechat.admin.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 승인 · 거부 응답입니다.
 * 승인되면 관리자 ID(adminId)를 보여 주고,
 * 거부되면 관리자가 아니므로 adminId를 응답에서 뺍니다.
 */

@Getter
@RequiredArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminStatusUpdateResponse {

	private final Long userId;
	private final Long adminId;
	private final AdminStatus status;
	private final AdminRole role;
}
