package com.realtimechat.admin.dto.request;

import com.realtimechat.admin.enums.AdminStatus;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 승인 · 거부 요청입니다.
 * status는 APPROVED 또는 REJECTED이고, 거부할 때는 reason이 필요합니다.
 */

@Getter
@NoArgsConstructor
public class AdminStatusUpdateRequest {

	private AdminStatus status;

	// 거부 사유 (거부할 때만 필수, 서비스에서 확인)
	@Size(max = 255, message = "거부 사유는 255자 이내여야 합니다.")
	private String reason;
}
