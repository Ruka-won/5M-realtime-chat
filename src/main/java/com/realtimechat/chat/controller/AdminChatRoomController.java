package com.realtimechat.chat.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.chat.dto.response.AdminChatRoomPageResponse;
import com.realtimechat.chat.service.ChatRoomService;
import com.realtimechat.common.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/chat-rooms")
public class AdminChatRoomController {

	private final ChatRoomService chatRoomService;

	@GetMapping
	public ResponseEntity<ApiResponse<AdminChatRoomPageResponse>> getAdminChatRooms(
		@AuthenticationPrincipal Long userId,
		@RequestParam(required = false) String orderNumber,
		@RequestParam(required = false) String userName,
		@RequestParam(required = false) String productName,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		// 서비스 호출로 전체 채팅방 목록 조회
		AdminChatRoomPageResponse response = chatRoomService.getAdminChatRooms(
			userId,
			orderNumber,
			userName,
			productName,
			PageRequest.of(page, size)
		);

		// 공통 응답 DTO 반환
		return ResponseEntity.ok(ApiResponse.ok(response));
	}
}
