package com.realtimechat.chat.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatMessageListResponse {

	private final List<ChatMessageResponse> messages;
	private final boolean hasNext;
}
