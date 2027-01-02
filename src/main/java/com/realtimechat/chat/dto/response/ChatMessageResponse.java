package com.realtimechat.chat.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatMessageResponse {

	private final Long messageId;
	private final Long senderId;
	private final String senderName;
	private final String content;
	private final LocalDateTime createdAt;
}
