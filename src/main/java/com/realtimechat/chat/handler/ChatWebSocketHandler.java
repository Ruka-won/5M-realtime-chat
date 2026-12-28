package com.realtimechat.chat.handler;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.realtimechat.chat.domain.ChatMessage;
import com.realtimechat.chat.repository.ChatMessageRepository;
import com.realtimechat.chat.repository.ChatRoomRepository;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

	private final ChatSessionManager sessionManager;
	private final ChatRoomRepository chatRoomRepository;
	private final ChatMessageRepository chatMessageRepository;
	private final ObjectMapper objectMapper;

	public record WsPayload(
		String type,        // JOIN, CHAT
		Long chatRoomId,
		Long senderId,
		String senderRole,  // MEMBER, ADMIN
		String content
	) {}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) {
		// 필요 시 쿼리/핸드셰이크 속성에서 인증 정보 검증
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		WsPayload payload = objectMapper.readValue(message.getPayload(), WsPayload.class);
		if (payload.chatRoomId() == null) {
			return;
		}

		if ("JOIN".equals(payload.type())) {
			sessionManager.join(payload.chatRoomId(), session);
			return;
		}

		if (payload.content() == null || payload.content().isBlank()) {
			return;
		}

		var room = chatRoomRepository.findById(payload.chatRoomId())
			.orElseThrow(() -> new IllegalArgumentException("채팅방이 없습니다: " + payload.chatRoomId()));

		ChatMessage saved = chatMessageRepository.save(
			ChatMessage.builder()
				.chatRoomId(payload.chatRoomId())
				.senderId(payload.senderId())
				.senderRole(payload.senderRole() != null ? payload.senderRole() : "MEMBER")
				.content(payload.content())
				.build()
		);

		Instant now = saved.getCreatedAt();
		room.updateLastMessageAt(now);
		chatRoomRepository.save(room);

		String out = objectMapper.writeValueAsString(Map.of(
			"type", "CHAT",
			"messageId", saved.getId(),
			"chatRoomId", saved.getChatRoomId(),
			"senderId", saved.getSenderId(),
			"senderRole", saved.getSenderRole(),
			"content", saved.getContent(),
			"createdAt", now.toString()
		));

		sessionManager.broadcast(payload.chatRoomId(), out);
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		sessionManager.removeSession(session);
	}
}