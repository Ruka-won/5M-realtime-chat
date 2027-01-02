package com.realtimechat.chat.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatRoomCreateResponse {

	private final Long chatRoomId;
	private final Long orderId;
}
