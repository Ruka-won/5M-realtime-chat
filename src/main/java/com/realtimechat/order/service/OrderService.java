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

/** 주문 생성·조회·상태 변경 서비스이다. */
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

	/**
	 * 주문을 생성한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param request 주문 생성 요청
	 * @return 주문 생성 응답
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED, 장바구니가 없으면 CART_NOT_FOUND, 장바구니가 비면 CART_EMPTY, 상품이 없으면 PRODUCT_NOT_FOUND, 품절이면 PRODUCT_SOLD_OUT, 판매 중이 아니면 PRODUCT_NOT_ON_SALE, 재고가 부족하면 PRODUCT_STOCK_NOT_ENOUGH
	 */
	@Transactional
	public OrderCreateResponse createOrder(Long userId, OrderCreateRequest request) {

		// 회원 찾기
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

		// 상품 조회
		Map<Long, Product> lockedProducts = new HashMap<>();
		for (CartItem cartItem : cartItems) {
			Product product = productRepository.findByIdAndDeletedAtIsNull(cartItem.getProduct().getId())
				.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
			lockedProducts.put(product.getId(), product);
		}

		// 재고 확인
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

		// 주문 만들기
		Order newOrder = Order.builder()
			.user(user)
			.status(OrderStatus.PENDING)
			.totalAmount(totalAmount)
			.shippingAddress(request.getShippingAddress())
			.build();

		Order order = orderRepository.save(newOrder);

		// 주문번호 만들기
		String orderNumber = "ORD-"
			+ LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
			+ "-" + String.format("%06d", order.getId());
		order.updateOrderNumber(orderNumber);

		// 결제 만들기
		Payment payment = Payment.builder()
			.order(order)
			.paymentId(UUID.randomUUID().toString())
			.amount(totalAmount)
			.status(PaymentStatus.READY)
			.build();
		paymentRepository.save(payment);

		// 재고 차감·항목 저장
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

		// 반환
		return new OrderCreateResponse(
			order.getId(),
			order.getTotalAmount(),
			order.getStatus(),
			payment.getPaymentId()
		);
	}

	/**
	 * 내 주문 목록을 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param pageable 페이지 정보
	 * @return 주문 목록 응답
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED
	 */
	public PageResponse<OrderListResponse> getOrders(Long userId, Pageable pageable) {

		// 회원 찾기
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 주문 찾기
		Page<Order> orderPage = orderRepository
			.findAllByUserIdAndDeletedAtIsNull(userId, pageable);

		// 응답으로 바꾸기
		Page<OrderListResponse> orderListPage = orderPage.map(order -> new OrderListResponse(
			order.getId(),
			order.getStatus(),
			order.getCreatedAt()
		));

		// 반환
		return PageResponse.from(orderListPage);
	}

	/**
	 * 내 주문 상세를 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param orderId 주문 ID
	 * @return 주문 상세 응답
	 * @throws BusinessException 회원이 없으면 UNAUTHORIZED, 내 주문이 아니면 ORDER_NOT_FOUND
	 */
	public OrderDetailResponse getOrderDetail(Long userId, Long orderId) {

		// 회원 찾기
		if (userId == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}

		userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

		// 주문 찾기
		Order order = orderRepository.findByIdAndUserIdAndDeletedAtIsNull(orderId, userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		// 주문 항목 찾기
		List<OrderItem> orderItems = orderItemRepository
			.findAllByOrderIdAndDeletedAtIsNullOrderByIdAsc(order.getId());

		// 응답으로 바꾸기
		List<OrderItemResponse> itemList = orderItems.stream()
			.map(orderItem -> new OrderItemResponse(
				orderItem.getId(),
				orderItem.getProduct().getId(),
				orderItem.getProductName(),
				orderItem.getUnitPrice(),
				orderItem.getQuantity()
			))
			.toList();

		// 반환
		return new OrderDetailResponse(
			order.getId(),
			order.getStatus(),
			order.getTotalAmount(),
			order.getShippingAddress(),
			order.getCreatedAt(),
			itemList
		);
	}

	/**
	 * 관리자 주문 목록을 조회한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param keyword 검색어
	 * @param status 주문 상태
	 * @param pageable 페이지 정보
	 * @return 주문 목록 응답
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN
	 */
	public AdminOrderPageResponse getAdminOrders(
		Long userId,
		String keyword,
		OrderStatus status,
		Pageable pageable
	) {
		// 관리자 찾기
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 검색어 정리
		String trimmedKeyword = keyword == null || keyword.isBlank() ? null : keyword.strip();

		// 주문 찾기
		Page<Order> orderPage = orderRepository.findAdminOrders(trimmedKeyword, status, pageable);

		// 응답으로 바꾸기
		List<AdminOrderListResponse> content = orderPage.getContent().stream()
			.map(order -> new AdminOrderListResponse(
				order.getId(),
				order.getOrderNumber(),
				order.getUser() == null ? null : order.getUser().getEmail(),
				order.getStatus(),
				order.getTotalAmount()
			))
			.toList();

		// 반환
		return new AdminOrderPageResponse(
			content,
			orderPage.getNumber(),
			orderPage.getSize(),
			orderPage.getTotalElements(),
			orderPage.getTotalPages()
		);
	}

	/**
	 * 주문 상태를 변경한다.
	 *
	 * @param userId 로그인한 회원 ID
	 * @param orderId 주문 ID
	 * @param request 상태 변경 요청
	 * @return 상태 변경 응답
	 * @throws BusinessException 승인된 관리자가 아니면 FORBIDDEN, 주문이 없으면 ORDER_NOT_FOUND, 허용되지 않은 전이면 INVALID_INPUT
	 */
	@Transactional
	public OrderStatusUpdateResponse updateOrderStatus(
		Long userId,
		Long orderId,
		OrderStatusUpdateRequest request
	) {
		// 관리자 찾기
		Admin admin = adminRepository.findByUserIdAndDeletedAtIsNull(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));

		// 승인된 관리자만 가능
		if (admin.getStatus() != AdminStatus.APPROVED
			|| (admin.getRole() != AdminRole.ADMIN && admin.getRole() != AdminRole.SUPER_ADMIN)) {
			throw new BusinessException(ErrorCode.FORBIDDEN);
		}

		// 주문 찾기
		Order order = orderRepository.findByIdAndDeletedAtIsNull(orderId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		// 상태 변경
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

		// 반환
		return new OrderStatusUpdateResponse(order.getId(), order.getStatus());
	}
}