package com.realtimechat.chat.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.chat.dto.request.ChatRoomCreateRequest;
import com.realtimechat.chat.dto.response.AdminChatRoomListResponse;
import com.realtimechat.chat.dto.response.AdminChatRoomPageResponse;
import com.realtimechat.chat.dto.response.ChatMessageListResponse;
import com.realtimechat.chat.dto.response.ChatMessageResponse;
import com.realtimechat.chat.dto.response.ChatRoomCreateResponse;
import com.realtimechat.chat.dto.response.ChatRoomListResponse;
import com.realtimechat.chat.dto.response.ChatRoomPageResponse;
import com.realtimechat.chat.entity.ChatMessage;
import com.realtimechat.chat.entity.ChatRoom;
import com.realtimechat.chat.repository.ChatMessageRepository;
import com.realtimechat.chat.repository.ChatRoomRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.order.entity.Order;
import com.realtimechat.order.entity.OrderItem;
import com.realtimechat.order.repository.OrderItemRepository;
import com.realtimechat.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatRoomService {

	private final ChatRoomRepository chatRoomRepository;
	private final ChatMessageRepository chatMessageRepository;
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final AdminRepository adminRepository;

	public record ChatRoomCreateResult(ChatRoomCreateResponse response, boolean created) {
	}

	@Transactional
	public ChatRoomCreateResult createChatRoom(Long userId, ChatRoomCreateRequest request) {
		// 로그인하지 않은 회원은 채팅방을 만들 수 없다
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 내 주문이 아니면 없는 주문과 같은 응답을 준다
		Order order = orderRepository.findByIdAndUserIdAndDeletedAtIsNull(request.getOrderId(), userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		// 같은 주문으로 동시에 요청이 들어와도 방이 두 개 생기지 않게 주문 행을 잠근다
		orderRepository.findByIdForUpdate(order.getId());

		// 이미 만들어진 방이 있으면 새로 만들지 않고 기존 방을 반환한다
		Optional<ChatRoom> existingRoom = chatRoomRepository.findByOrder_Id(order.getId());
		if (existingRoom.isPresent()) {
			ChatRoom chatRoom = existingRoom.get();
			if (chatRoom.getUser() == null || !chatRoom.getUser().getId().equals(userId)) {
				throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
			}
			return new ChatRoomCreateResult(
				new ChatRoomCreateResponse(chatRoom.getId(), order.getId()), false);
		}

		// 문의한 회원과 주문을 연결해 채팅방을 저장한다
		ChatRoom chatRoom = chatRoomRepository.save(ChatRoom.builder()
			.order(order)
			.user(order.getUser())
			.build());

		return new ChatRoomCreateResult(
			new ChatRoomCreateResponse(chatRoom.getId(), order.getId()), true);
	}

	@Transactional(readOnly = true)
	public ChatRoomPageResponse getMyChatRooms(Long userId, Pageable pageable) {
		// 로그인하지 않은 회원은 내 채팅 목록을 볼 수 없다
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 내 방만 페이지 조회
		Page<ChatRoom> chatRoomPage = chatRoomRepository.findMyChatRooms(userId, pageable);

		// 조회된 방들의 마지막 메시지를 한 번에 가져온다
		List<Long> chatRoomIds = chatRoomPage.getContent().stream()
			.map(ChatRoom::getId)
			.toList();

		Map<Long, ChatMessage> latestMessageByRoomId = chatRoomIds.isEmpty()
			? Map.of()
			: chatMessageRepository.findLatestMessages(chatRoomIds).stream()
				.collect(Collectors.toMap(
					message -> message.getChatRoom().getId(),
					message -> message
				));

		// 채팅방 목록을 응답 DTO 목록으로 변환
		List<ChatRoomListResponse> content = chatRoomPage.getContent().stream()
			.map(chatRoom -> {
				ChatMessage latestMessage = latestMessageByRoomId.get(chatRoom.getId());

				return new ChatRoomListResponse(
					chatRoom.getId(),
					chatRoom.getOrder() == null ? null : chatRoom.getOrder().getOrderNumber(),
					latestMessage == null ? null : latestMessage.getContent(),
					latestMessage == null ? null : latestMessage.getCreatedAt()
				);
			})
			.toList();

		// 응답 DTO 반환
		return new ChatRoomPageResponse(
			content,
			chatRoomPage.getNumber(),
			chatRoomPage.getSize(),
			chatRoomPage.getTotalElements(),
			chatRoomPage.getTotalPages()
		);
	}

	@Transactional(readOnly = true)
	public ChatMessageListResponse getMessages(
		Long userId,
		Long chatRoomId,
		Long lastMessageId,
		int size
	) {
		// 로그인하지 않은 회원은 메시지를 볼 수 없다
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		// 방이 없거나 내 방이 아니고 관리자도 아니면 볼 수 없다
		ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		boolean myRoom = chatRoom.getUser() != null
			&& chatRoom.getUser().getId().equals(userId);

		if (!myRoom) {
			Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

			if (admin.getStatus() != AdminStatus.APPROVED
				|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
				throw new BusinessException(ErrorCode.FORBIDDEN);
			}
		}

		// 다음 페이지가 있는지 알 수 있게 하나 더 조회한다
		List<ChatMessage> foundMessages = chatMessageRepository.findMessages(
			chatRoomId, lastMessageId, PageRequest.of(0, size + 1));

		boolean hasNext = foundMessages.size() > size;
		List<ChatMessage> messages = hasNext
			? foundMessages.subList(0, size)
			: foundMessages;

		// 메시지 목록을 응답 DTO 목록으로 변환
		List<ChatMessageResponse> messageResponses = messages.stream()
			.map(message -> new ChatMessageResponse(
				message.getId(),
				message.getSender() == null ? null : message.getSender().getId(),
				message.getSender() == null ? null : message.getSender().getName(),
				message.getContent(),
				message.getCreatedAt()
			))
			.toList();

		// 응답 DTO 반환
		return new ChatMessageListResponse(messageResponses, hasNext);
	}

	@Transactional(readOnly = true)
	public AdminChatRoomPageResponse getAdminChatRooms(
		Long userId,
		String orderNumber,
		String userName,
		String productName,
		Pageable pageable
	) {
		// 로그인한 회원으로 관리자 조회
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자나 최고 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 검색어 앞뒤 공백 제거
		String trimmedOrderNumber =
			orderNumber == null || orderNumber.isBlank() ? null : orderNumber.strip();
		String trimmedUserName =
			userName == null || userName.isBlank() ? null : userName.strip();
		String trimmedProductName =
			productName == null || productName.isBlank() ? null : productName.strip();

		// 주문번호, 유저 이름, 상품 이름으로 전체 채팅방 목록 조회
		Page<ChatRoom> chatRoomPage = chatRoomRepository.findAdminChatRooms(
			trimmedOrderNumber, trimmedUserName, trimmedProductName, pageable);

		// 조회된 방들의 주문 항목을 한 번에 가져온다
		List<Long> orderIds = chatRoomPage.getContent().stream()
			.filter(chatRoom -> chatRoom.getOrder() != null)
			.map(chatRoom -> chatRoom.getOrder().getId())
			.toList();

		Map<Long, List<OrderItem>> orderItemsByOrderId = orderIds.isEmpty()
			? Map.of()
			: orderItemRepository.findAllByOrderIdInAndDeletedAtIsNullOrderByIdAsc(orderIds)
				.stream()
				.collect(Collectors.groupingBy(orderItem -> orderItem.getOrder().getId()));

		// 채팅방 목록을 응답 DTO 목록으로 변환
		List<AdminChatRoomListResponse> content = chatRoomPage.getContent().stream()
			.map(chatRoom -> {
				List<OrderItem> orderItems = chatRoom.getOrder() == null
					? List.of()
					: orderItemsByOrderId.getOrDefault(chatRoom.getOrder().getId(), List.of());

				String productSummary = null;
				if (!orderItems.isEmpty()) {
					productSummary = orderItems.get(0).getProductName();
					if (orderItems.size() > 1) {
						productSummary += " 외 " + (orderItems.size() - 1) + "건";
					}
				}

				return new AdminChatRoomListResponse(
					chatRoom.getId(),
					chatRoom.getOrder() == null ? null : chatRoom.getOrder().getOrderNumber(),
					chatRoom.getUser() == null ? null : chatRoom.getUser().getName(),
					productSummary
				);
			})
			.toList();

		// 응답 DTO 반환
		return new AdminChatRoomPageResponse(
			content,
			chatRoomPage.getNumber(),
			chatRoomPage.getSize(),
			chatRoomPage.getTotalElements(),
			chatRoomPage.getTotalPages()
		);
	}
}
