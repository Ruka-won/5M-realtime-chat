package com.realtimechat.chat.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class AdminChatRoomListResponse {

	private final Long chatRoomId;
	private final String orderNumber;
	private final String userName;
	private final String productSummary;
}
