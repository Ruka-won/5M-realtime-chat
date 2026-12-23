package com.realtimechat.admin.dto.request;

import com.realtimechat.admin.enums.AdminStatus;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 *  관리자 승인 및 거부 요청 입니다. status는 APPROVED 또는 REJECTED 입니다
 */

@Getter
@NoArgsConstructor
public class AdminStatusUpdateRequest {

	private AdminStatus status;
}
