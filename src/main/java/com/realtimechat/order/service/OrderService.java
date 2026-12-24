package com.realtimechat.order.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.cart.entity.Cart;
import com.realtimechat.cart.entity.CartItem;
import com.realtimechat.cart.repository.CartItemRepository;
import com.realtimechat.cart.repository.CartRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.order.dto.request.OrderCreateRequest;
import com.realtimechat.order.dto.response.OrderCreateResponse;
import com.realtimechat.order.dto.response.OrderDetailResponse;
import com.realtimechat.order.dto.response.OrderItemResponse;
import com.realtimechat.order.dto.response.OrderListResponse;
import com.realtimechat.order.entity.Order;
import com.realtimechat.order.entity.OrderItem;
import com.realtimechat.order.enums.OrderStatus;
import com.realtimechat.order.repository.OrderItemRepository;
import com.realtimechat.order.repository.OrderRepository;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final UserRepository userRepository;

	@Transactional
	public OrderCreateResponse createOrder(Long userId, OrderCreateRequest request) {

		// 1. 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 장바구니 조회
		Cart cart = cartRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CART_NOT_FOUND));

		// 장바구니 항목 조회
		List<CartItem> cartItems = cartItemRepository
			.findAllByCartIdAndDeletedAtIsNull(cart.getId());
		if (cartItems.isEmpty()) {
			throw new BusinessException(ErrorCode.CART_EMPTY);
		}

		// 주문 가능한 상품인지 확인하고 총 주문 금액 계산
		int totalAmount = 0;

		for (CartItem cartItem : cartItems) {
			Product product = cartItem.getProduct();

			if (product.isDeleted()) {
				throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
			}
			if (product.getStatus() == ProductStatus.SOLDOUT) {
				throw new BusinessException(ErrorCode.PRODUCT_SOLD_OUT);
			}
			if (product.getStatus() != ProductStatus.ON_SALE) {
				throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE);
			}
			if (product.getStock() < cartItem.getQuantity()) {
				throw new BusinessException(ErrorCode.PRODUCT_STOCK_NOT_ENOUGH);
			}
			totalAmount += product.getPrice() * cartItem.getQuantity();
		}

		// 주문 생성
		Order newOrder = Order.builder()
			.user(user)
			.status(OrderStatus.PENDING)
			.totalAmount(totalAmount)
			.shippingAddress(request.getShippingAddress())
			.build();

		Order order = orderRepository.save(newOrder);

		// 재고 차감, 주문 항목 저장, 장바구니 항목 삭제
		for (CartItem cartItem : cartItems) {
			Product product = cartItem.getProduct();
			product.decreaseStock(cartItem.getQuantity());
			OrderItem newOrderItem = OrderItem.builder()
				.order(order)
				.product(product)
				.productName(product.getName())
				.unitPrice(product.getPrice())
				.quantity(cartItem.getQuantity())
				.build();
			orderItemRepository.save(newOrderItem);
			cartItem.softDelete();
		}

		// 주문 ID, 상태, 총 금액을 담은 응답 DTO 반환
		return new OrderCreateResponse(
			order.getId(),
			order.getTotalAmount(),
			order.getStatus()
		);
	}

	public PageResponse<OrderListResponse> getOrders(Long userId, Pageable pageable) {

		// 1. 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 2. 내 주문만 페이지 조회
		Page<Order> orderPage = orderRepository
			.findAllByUserIdAndDeletedAtIsNull(userId, pageable);

		// 3. 응답 DTO 변환
		List<OrderListResponse> orderList = orderPage.stream()
			.map(order -> new OrderListResponse(
				order.getId(),
				order.getStatus(),
				order.getCreatedAt()
			))
			.toList();

		// 4. 페이지 정보와 함께 PageResponse 조립
		Page<OrderListResponse> orderListPage = new PageImpl<>(
			orderList,
			pageable,
			orderPage.getTotalElements()
		);

		// 5. 결과 반환
		return PageResponse.from(orderListPage);
	}


	public OrderDetailResponse getOrderDetail(Long userId, Long orderId) {

		// 1. 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 2. 내 주문 단건 조회
		Order order = orderRepository.findByIdAndUserIdAndDeletedAtIsNull(orderId, userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		// 3. 주문 항목 조회
		List<OrderItem> orderItems = orderItemRepository
			.findAllByOrderIdAndDeletedAtIsNullOrderByIdAsc(order.getId());

		// 4. 주문 항목 응답 DTO 변환
		List<OrderItemResponse> itemList = orderItems.stream()
			.map(orderItem -> new OrderItemResponse(
				orderItem.getId(),
				orderItem.getProduct().getId(),
				orderItem.getProductName(),
				orderItem.getUnitPrice(),
				orderItem.getQuantity()
			))
			.toList();

		// 5. 결과 반환
		return new OrderDetailResponse(
			order.getId(),
			order.getStatus(),
			order.getTotalAmount(),
			order.getShippingAddress(),
			order.getCreatedAt(),
			itemList
		);
	}
}