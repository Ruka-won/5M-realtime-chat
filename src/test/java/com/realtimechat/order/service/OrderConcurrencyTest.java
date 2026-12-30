package com.realtimechat.order.service;

import static org.assertj.core.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import com.realtimechat.cart.entity.Cart;
import com.realtimechat.cart.entity.CartItem;
import com.realtimechat.cart.repository.CartItemRepository;
import com.realtimechat.cart.repository.CartRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.order.dto.request.OrderCreateRequest;
import com.realtimechat.product.entity.Product;
import com.realtimechat.product.enums.ProductStatus;
import com.realtimechat.product.enums.SaleType;
import com.realtimechat.product.repository.ProductRepository;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

// 로컬은 동시성 테스트 DB, CI는 환경 변수로 받은 DB를 사용
// @TestPropertySource(properties = {
// 	"spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3307/realtime_chat_test?serverTimezone=Asia/Seoul&characterEncoding=UTF-8}",
// 	"spring.jpa.show-sql=false"
// })
// @SpringBootTest
// class OrderConcurrencyTest {

// 	private static final int USER_COUNT = 30;
// 	private static final int QUANTITY = 5;
// 	private static final int STOCK = 50;

// 	@Autowired
// 	private OrderService orderService;

// 	@Autowired
// 	private UserRepository userRepository;

// 	@Autowired
// 	private ProductRepository productRepository;

// 	@Autowired
// 	private CartRepository cartRepository;

// 	@Autowired
// 	private CartItemRepository cartItemRepository;

// 	@Autowired
// 	private JdbcTemplate jdbcTemplate;

// 	private Long productId;
// 	private final List<Long> userIds = new ArrayList<>();

// 	@AfterEach
// 	void cleanUp() {
// 		if (userIds.isEmpty()) {
// 			return;
// 		}

// 		String placeholders = String.join(",", Collections.nCopies(userIds.size(), "?"));
// 		Object[] args = userIds.toArray();

// 		jdbcTemplate.update(
// 			"delete from payments where order_id in (select id from orders where user_id in ("
// 				+ placeholders + "))", args);
// 		jdbcTemplate.update(
// 			"delete from order_items where order_id in (select id from orders where user_id in ("
// 				+ placeholders + "))", args);
// 		jdbcTemplate.update("delete from orders where user_id in (" + placeholders + ")", args);
// 		jdbcTemplate.update("delete from cart_items where user_id in (" + placeholders + ")", args);
// 		jdbcTemplate.update("delete from carts where user_id in (" + placeholders + ")", args);
// 		jdbcTemplate.update("delete from products where id = ?", productId);
// 		jdbcTemplate.update("delete from users where id in (" + placeholders + ")", args);
// 	}

// 	@Test
// 	@DisplayName("재고 50개인 특가 상품을 30명이 각 5개씩 동시에 주문")
// 	void createOrderConcurrently() throws InterruptedException {
// 		// 특가 상품과 사용자별 장바구니 준비
// 		Product product = productRepository.save(Product.builder()
// 			.name("동시성 테스트 특가 상품")
// 			.price(1000)
// 			.stock(STOCK)
// 			.description("동시성 테스트 상품")
// 			.status(ProductStatus.ON_SALE)
// 			.saleType(SaleType.SPECIAL)
// 			.build());
// 		productId = product.getId();

// 		String suffix = UUID.randomUUID().toString().substring(0, 8);
// 		List<User> users = new ArrayList<>();
// 		for (int i = 0; i < USER_COUNT; i++) {
// 			users.add(User.builder()
// 				.email("concurrency-" + suffix + "-" + i + "@test.com")
// 				.password("password1!")
// 				.name("동시성사용자" + i)
// 				.phone(String.format("010%08d", i))
// 				.birthDate("000101")
// 				.build());
// 		}
// 		userRepository.saveAll(users);
// 		users.forEach(user -> userIds.add(user.getId()));

// 		List<Cart> carts = users.stream()
// 			.map(user -> Cart.builder().user(user).build())
// 			.toList();
// 		cartRepository.saveAll(carts);

// 		List<CartItem> cartItems = new ArrayList<>();
// 		for (int i = 0; i < USER_COUNT; i++) {
// 			cartItems.add(CartItem.builder()
// 				.cart(carts.get(i))
// 				.user(users.get(i))
// 				.product(product)
// 				.quantity(QUANTITY)
// 				.build());
// 		}
// 		cartItemRepository.saveAll(cartItems);

// 		// 30개 스레드가 같은 시점에 주문을 시작하도록 준비
// 		ExecutorService executorService = Executors.newFixedThreadPool(USER_COUNT);
// 		CyclicBarrier barrier = new CyclicBarrier(USER_COUNT);
// 		CountDownLatch latch = new CountDownLatch(USER_COUNT);
// 		AtomicInteger successCount = new AtomicInteger();
// 		AtomicInteger soldOutCount = new AtomicInteger();
// 		Queue<Throwable> unexpectedFailures = new ConcurrentLinkedQueue<>();

// 		for (Long userId : userIds) {
// 			executorService.submit(() -> {
// 				try {
// 					barrier.await(10, TimeUnit.SECONDS);
// 					orderService.createOrder(userId, new OrderCreateRequest("서울시 테스트구"));
// 					successCount.incrementAndGet();
// 				} catch (BusinessException e) {
// 					if (e.getErrorCode() == ErrorCode.PRODUCT_SOLD_OUT) {
// 						soldOutCount.incrementAndGet();
// 					} else {
// 						unexpectedFailures.add(e);
// 					}
// 				} catch (Exception e) {
// 					unexpectedFailures.add(e);
// 				} finally {
// 					latch.countDown();
// 				}
// 			});
// 		}

// 		boolean finished = latch.await(30, TimeUnit.SECONDS);
// 		executorService.shutdownNow();

// 		// 최종 재고와 실제 주문 수량 확인
// 		Product resultProduct = productRepository.findById(productId).orElseThrow();
// 		String placeholders = String.join(",", Collections.nCopies(userIds.size(), "?"));
// 		Integer orderCount = jdbcTemplate.queryForObject(
// 			"select count(*) from orders where user_id in (" + placeholders + ")",
// 			Integer.class, userIds.toArray());
// 		Integer soldQuantity = jdbcTemplate.queryForObject(
// 			"select coalesce(sum(oi.quantity), 0) from order_items oi "
// 				+ "join orders o on oi.order_id = o.id where o.user_id in (" + placeholders + ")",
// 			Integer.class, userIds.toArray());

// 		System.out.println("""
// 			{
// 			  "successCount": %d,
// 			  "soldOutCount": %d,
// 			  "unexpectedFailureCount": %d,
// 			  "orderCount": %d,
// 			  "soldQuantity": %d,
// 			  "finalStock": %d,
// 			  "finalStatus": "%s"
// 			}
// 			""".formatted(
// 			successCount.get(),
// 			soldOutCount.get(),
// 			unexpectedFailures.size(),
// 			orderCount,
// 			soldQuantity,
// 			resultProduct.getStock(),
// 			resultProduct.getStatus()
// 		));
// 		unexpectedFailures.forEach(Throwable::printStackTrace);

// 		assertThat(finished).isTrue();
// 		assertThat(successCount.get()).isEqualTo(10);
// 		assertThat(soldOutCount.get()).isEqualTo(20);
// 		assertThat(unexpectedFailures).isEmpty();
// 		assertThat(orderCount).isEqualTo(10);
// 		assertThat(soldQuantity).isEqualTo(50);
// 		assertThat(resultProduct.getStock()).isZero();
// 		assertThat(resultProduct.getStatus()).isEqualTo(ProductStatus.SOLDOUT);
// 	}
// }
