package com.realtimechat.chat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.chat.entity.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

	Optional<ChatRoom> findByOrder_Id(Long orderId);

	List<ChatRoom> findAllByOrderByIdDesc();

	@Query("""
		select c from ChatRoom c
		left join fetch c.order o
		where c.user.id = :userId
		order by (
			select max(m.id) from ChatMessage m where m.chatRoom = c
		) desc nulls last, c.id desc
		""")
	Page<ChatRoom> findMyChatRooms(@Param("userId") Long userId, Pageable pageable);

	@Query("""
		select c from ChatRoom c
		left join fetch c.order o
		left join fetch c.user u
		where (:orderNumber is null
			or lower(o.orderNumber) like lower(concat('%', :orderNumber, '%')))
		and (:userName is null
			or lower(u.name) like lower(concat('%', :userName, '%')))
		and (:productName is null
			or exists (
				select 1 from OrderItem oi
				where oi.order = o
				and oi.deletedAt is null
				and lower(oi.productName) like lower(concat('%', :productName, '%'))
			))
		order by c.id desc
		""")
	Page<ChatRoom> findAdminChatRooms(
		@Param("orderNumber") String orderNumber,
		@Param("userName") String userName,
		@Param("productName") String productName,
		Pageable pageable
	);
}
