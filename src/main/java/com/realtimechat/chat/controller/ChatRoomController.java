package com.realtimechat.chat.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.chat.dto.request.ChatRoomCreateRequest;
import com.realtimechat.chat.dto.response.ChatMessageListResponse;
import com.realtimechat.chat.dto.response.ChatRoomCreateResponse;
import com.realtimechat.chat.dto.response.ChatRoomPageResponse;
import com.realtimechat.chat.service.ChatRoomService;
import com.realtimechat.chat.service.ChatRoomService.ChatRoomCreateResult;
import com.realtimechat.common.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat-rooms")
public class ChatRoomController {

	private final ChatRoomService chatRoomService;

	@PostMapping
	public ResponseEntity<ApiResponse<ChatRoomCreateResponse>> createChatRoom(
		@AuthenticationPrincipal Long userId,
		@RequestBody ChatRoomCreateRequest request
	) {
		// 서비스 호출로 주문에 대한 채팅방 생성 또는 기존 방 조회
		ChatRoomCreateResult result = chatRoomService.createChatRoom(userId, request);

		// 새로 만든 방은 201, 이미 있던 방은 200으로 반환한다
		if (result.created()) {
			return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.created(result.response()));
		}
		return ResponseEntity.ok(ApiResponse.ok(result.response()));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<ChatRoomPageResponse>> getMyChatRooms(
		@AuthenticationPrincipal Long userId,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		// 서비스 호출로 내 채팅방 목록 조회
		ChatRoomPageResponse response = chatRoomService.getMyChatRooms(
			userId,
			PageRequest.of(page, size)
		);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}

	@GetMapping("/{chatRoomId}/messages")
	public ResponseEntity<ApiResponse<ChatMessageListResponse>> getMessages(
		@AuthenticationPrincipal Long userId,
		@PathVariable("chatRoomId") Long chatRoomId,
		@RequestParam(required = false) Long lastMessageId,
		@RequestParam(defaultValue = "20") int size
	) {
		// 서비스 호출로 채팅방 메시지 조회
		ChatMessageListResponse response = chatRoomService.getMessages(
			userId,
			chatRoomId,
			lastMessageId,
			size
		);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
