package com.realtimechat.chat.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class AdminChatRoomPageResponse {

	private final List<AdminChatRoomListResponse> content;
	private final int page;
	private final int size;
	private final long totalElements;
	private final int totalPages;
}
