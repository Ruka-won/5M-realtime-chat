package com.realtimechat.chat.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.chat.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

	List<ChatMessage> findByChatRoom_IdOrderByIdDesc(Long chatRoomId, Pageable pageable);

	List<ChatMessage> findByChatRoom_IdAndIdLessThanOrderByIdDesc(
		Long chatRoomId, Long cursorId, Pageable pageable);

	@Query("""
		select m from ChatMessage m
		where m.chatRoom.id in :chatRoomIds
		and m.id = (
			select max(m2.id) from ChatMessage m2 where m2.chatRoom = m.chatRoom
		)
		""")
	List<ChatMessage> findLatestMessages(@Param("chatRoomIds") List<Long> chatRoomIds);

	@Query("""
		select m from ChatMessage m
		left join fetch m.sender s
		where m.chatRoom.id = :chatRoomId
		and (:lastMessageId is null or m.id < :lastMessageId)
		order by m.id desc
		""")
	List<ChatMessage> findMessages(
		@Param("chatRoomId") Long chatRoomId,
		@Param("lastMessageId") Long lastMessageId,
		Pageable pageable
	);
}
