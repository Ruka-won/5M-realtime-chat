package com.realtimechat.chat.dto.request;

import lombok.Getter;

@Getter
public class ChatRoomCreateRequest {

	private final Long orderId;

	public ChatRoomCreateRequest(Long orderId) {
		this.orderId = orderId;
	}
}
