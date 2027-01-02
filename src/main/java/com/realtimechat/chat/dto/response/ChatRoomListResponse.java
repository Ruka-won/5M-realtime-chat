package com.realtimechat.chat.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatRoomListResponse {

	private final Long chatRoomId;
	private final String orderNumber;
	private final String lastMessage;
	private final LocalDateTime lastMessageAt;
}
