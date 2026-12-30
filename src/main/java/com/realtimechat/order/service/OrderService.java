package com.realtimechat.order.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.cart.entity.Cart;
import com.realtimechat.cart.entity.CartItem;
import com.realtimechat.cart.repository.CartItemRepository;
import com.realtimechat.cart.repository.CartRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.order.dto.request.OrderCreateRequest;
import com.realtimechat.order.dto.request.OrderStatusUpdateRequest;
import com.realtimechat.order.dto.response.AdminOrderListResponse;
import com.realtimechat.order.dto.response.AdminOrderPageResponse;
import com.realtimechat.order.dto.response.OrderCreateResponse;
import com.realtimechat.order.dto.response.OrderDetailResponse;
import com.realtimechat.order.dto.response.OrderItemResponse;
import com.realtimechat.order.dto.response.OrderListResponse;
import com.realtimechat.order.dto.response.OrderStatusUpdateResponse;
import com.realtimechat.order.entity.Order;
import com.realtimechat.order.entity.OrderItem;
import com.realtimechat.order.enums.OrderStatus;
import com.realtimechat.order.repository.OrderItemRepository;
import com.realtimechat.order.repository.OrderRepository;
import com.realtimechat.payment.entity.Payment;
import com.realtimechat.payment.enums.PaymentStatus;
import com.realtimechat.payment.repository.PaymentRepository;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.repository.ProductRepository;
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
	private final ProductRepository productRepository;
	private final AdminRepository adminRepository;
	private final PaymentRepository paymentRepository;

	@Transactional
	public OrderCreateResponse createOrder(Long userId, OrderCreateRequest request) {

		// 로그인한 회원 조회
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

		/*
		// 상품 ID 순서로 행을 잠금(동시 주문의 데드락 방지)
		cartItems.sort(Comparator.comparing(cartItem -> cartItem.getProduct().getId()));

		Map<Long, Product> lockedProducts = new HashMap<>();
		for (CartItem cartItem : cartItems) {
			Product product = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
				.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
			lockedProducts.put(product.getId(), product);
		}
		*/

		// 비관적 락 없이 상품 조회(동시성 이슈 재현용)
		Map<Long, Product> lockedProducts = new HashMap<>();
		for (CartItem cartItem : cartItems) {
			Product product = productRepository.findByIdAndDeletedAtIsNull(cartItem.getProduct().getId())
				.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
			lockedProducts.put(product.getId(), product);
		}

		// 주문 가능한 상품인지 확인하고 총 주문 금액 계산
		int totalAmount = 0;

		for (CartItem cartItem : cartItems) {
			Product product = lockedProducts.get(cartItem.getProduct().getId());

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

		// 주문 ID로 주문번호 생성
		String orderNumber = "ORD-"
			+ LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
			+ "-" + String.format("%06d", order.getId());
		order.updateOrderNumber(orderNumber);

		// 결제 대기 상태로 결제 생성
		Payment payment = Payment.builder()
			.order(order)
			.paymentId(UUID.randomUUID().toString())
			.amount(totalAmount)
			.status(PaymentStatus.READY)
			.build();
		paymentRepository.save(payment);

		// 재고 차감, 주문 항목 저장, 장바구니 항목 삭제
		for (CartItem cartItem : cartItems) {
			Product product = lockedProducts.get(cartItem.getProduct().getId());
			product.decreaseStock(cartItem.getQuantity());
			OrderItem newOrderItem = OrderItem.builder()
				.order(order)
				.product(product)
				.productName(product.getName())
				.unitPrice(product.getPrice())
				.quantity(cartItem.getQuantity())
				.build();
			orderItemRepository.save(newOrderItem);
			cartItemRepository.delete(cartItem);
		}

		// 주문 ID, 총 금액, 상태, 결제 ID를 담은 응답 DTO 반환
		return new OrderCreateResponse(
			order.getId(),
			order.getTotalAmount(),
			order.getStatus(),
			payment.getPaymentId()
		);
	}

	public PageResponse<OrderListResponse> getOrders(Long userId, Pageable pageable) {

		// 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 내 주문만 페이지 조회
		Page<Order> orderPage = orderRepository
			.findAllByUserIdAndDeletedAtIsNull(userId, pageable);

		// 주문 목록을 응답 DTO 페이지로 변환
		Page<OrderListResponse> orderListPage = orderPage.map(order -> new OrderListResponse(
			order.getId(),
			order.getStatus(),
			order.getCreatedAt()
		));

		// 공통 페이지 응답 DTO 반환
		return PageResponse.from(orderListPage);
	}

	public OrderDetailResponse getOrderDetail(Long userId, Long orderId) {

		// 로그인한 회원 조회
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 내 주문 단건 조회
		Order order = orderRepository.findByIdAndUserIdAndDeletedAtIsNull(orderId, userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		// 주문 항목 조회
		List<OrderItem> orderItems = orderItemRepository
			.findAllByOrderIdAndDeletedAtIsNullOrderByIdAsc(order.getId());

		// 주문 항목을 응답 DTO 목록으로 변환
		List<OrderItemResponse> itemList = orderItems.stream()
			.map(orderItem -> new OrderItemResponse(
				orderItem.getId(),
				orderItem.getProduct().getId(),
				orderItem.getProductName(),
				orderItem.getUnitPrice(),
				orderItem.getQuantity()
			))
			.toList();

		// 주문 정보와 주문 항목을 담은 응답 DTO 반환
		return new OrderDetailResponse(
			order.getId(),
			order.getStatus(),
			order.getTotalAmount(),
			order.getShippingAddress(),
			order.getCreatedAt(),
			itemList
		);
	}

	public AdminOrderPageResponse getAdminOrders(
		Long userId,
		String keyword,
		OrderStatus status,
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
		String trimmedKeyword = keyword == null || keyword.isBlank() ? null : keyword.strip();

		// 이메일이나 주문번호, 상태로 전체 주문 목록 조회
		Page<Order> orderPage = orderRepository.findAdminOrders(trimmedKeyword, status, pageable);

		// 주문 목록을 응답 DTO 목록으로 변환
		List<AdminOrderListResponse> content = orderPage.getContent().stream()
			.map(order -> new AdminOrderListResponse(
				order.getId(),
				order.getOrderNumber(),
				order.getUser() == null ? null : order.getUser().getEmail(),
				order.getStatus(),
				order.getTotalAmount()
			))
			.toList();

		// 응답 DTO 반환
		return new AdminOrderPageResponse(
			content,
			orderPage.getNumber(),
			orderPage.getSize(),
			orderPage.getTotalElements(),
			orderPage.getTotalPages()
		);
	}

	@Transactional
	public OrderStatusUpdateResponse updateOrderStatus(
		Long userId,
		Long orderId,
		OrderStatusUpdateRequest request
	) {
		// 로그인한 회원으로 관리자 조회
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자나 최고 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 주문 ID로 삭제되지 않은 주문 조회
		Order order = orderRepository.findByIdAndDeletedAtIsNull(orderId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		// 주문 상태 정의에 있는 전이만 변경 가능
		if (order.getStatus() == OrderStatus.PENDING
			&& request.getStatus() == OrderStatus.PAID) {
			order.markPaid();
		} else if (order.getStatus() == OrderStatus.PENDING
			&& request.getStatus() == OrderStatus.CANCELLED) {
			order.cancelPending();
		} else if (order.getStatus() == OrderStatus.PAID
			&& request.getStatus() == OrderStatus.REFUNDED) {
			order.markRefunded();
		} else {
			throw new BusinessException(ErrorCode.INVALID_INPUT);
		}

		// 변경한 주문 ID와 상태를 담은 응답 DTO 반환
		return new OrderStatusUpdateResponse(order.getId(), order.getStatus());
	}
}
