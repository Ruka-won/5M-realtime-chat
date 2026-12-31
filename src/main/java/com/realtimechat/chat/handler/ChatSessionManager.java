package com.realtimechat.chat.handler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class ChatSessionManager {

	private final ConcurrentHashMap<Long, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();

	public void join(Long chatRoomId, WebSocketSession session) {
		rooms.computeIfAbsent(chatRoomId, k -> ConcurrentHashMap.newKeySet()).add(session);
	}

	public void leave(Long chatRoomId, WebSocketSession session) {
		Set<WebSocketSession> sessions = rooms.get(chatRoomId);
		if (sessions == null) {
			return;
		}
		sessions.remove(session);
		if (sessions.isEmpty()) {
			rooms.remove(chatRoomId, sessions);
		}
	}

	public void removeSession(WebSocketSession session) {
		rooms.keySet().forEach(roomId -> leave(roomId, session));
	}

	public void broadcast(Long chatRoomId, String jsonPayload) {
		Set<WebSocketSession> sessions = rooms.get(chatRoomId);
		if (sessions == null || sessions.isEmpty()) {
			return;
		}
		TextMessage message = new TextMessage(jsonPayload);
		for (WebSocketSession session : sessions) {
			if (!session.isOpen()) {
				leave(chatRoomId, session);
				continue;
			}
			synchronized (session) {
				try {
					session.sendMessage(message);
				} catch (IOException ignored) {
					leave(chatRoomId, session);
				}
			}
		}
	}
}