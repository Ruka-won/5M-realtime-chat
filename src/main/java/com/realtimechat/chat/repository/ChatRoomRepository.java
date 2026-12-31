package com.realtimechat.chat.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.chat.domain.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

	List<ChatRoom> findByMemberIdOrderByLastMessageAtDescIdDesc(Long memberId);

	List<ChatRoom> findAllByOrderByLastMessageAtDescIdDesc();
}