package com.realtimechat.payment;

import com.realtimechat.order.entity.Order;
import com.realtimechat.order.enums.OrderStatus;
import com.realtimechat.order.repository.OrderRepository;
import com.realtimechat.order.service.OrderPaymentService;
import com.realtimechat.payment.entity.Payment;
import com.realtimechat.payment.entity.Refund;
import com.realtimechat.payment.enums.PaymentStatus;
import com.realtimechat.payment.repository.PaymentRepository;
import com.realtimechat.payment.repository.RefundRepository;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PaymentRefundConcurrencyTest {

	@Autowired
	private OrderPaymentService orderPaymentService;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private PaymentRepository paymentRepository;

	@Autowired
	private RefundRepository refundRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@PersistenceContext
	private EntityManager entityManager;

	private TransactionTemplate txTemplate;
	private Long testOrderId;
	private Long createdTestUserId;

	@BeforeEach
	void setUp() {
		this.txTemplate = new TransactionTemplate(transactionManager);
		this.createdTestUserId = null;

		User user = userRepository.findAll().stream().findFirst()
			.orElseGet(() -> {
				Long userId = txTemplate.execute(status -> {
					String suffix = UUID.randomUUID().toString().substring(0, 8);
					String phoneTail = String.format("%08d", Math.abs(System.nanoTime()) % 100_000_000L);
					String phone = "010" + phoneTail;

					entityManager.createNativeQuery(
							"INSERT INTO users (email, password, name, phone, birth_date, created_at, updated_at) " +
								"VALUES (:email, :password, :name, :phone, :birthDate, NOW(6), NOW(6))"
						)
						.setParameter("email", "conc-test-" + suffix + "@example.com")
						.setParameter("password", "{noop}test-password-123!")
						.setParameter("name", "동시성테스터")
						.setParameter("phone", phone)
						.setParameter("birthDate", "990101")
						.executeUpdate();

					return ((Number) entityManager.createNativeQuery("SELECT LAST_INSERT_ID()")
						.getSingleResult()).longValue();
				});
				this.createdTestUserId = userId;
				return userRepository.findById(userId).orElseThrow();
			});

		Order order = txTemplate.execute(status -> {
			String orderNumber = "ORD-CONC-" + UUID.randomUUID().toString().substring(0, 8);
			entityManager.createNativeQuery(
					"INSERT INTO orders (user_id, order_number, status, total_amount, shipping_address, created_at, updated_at) " +
						"VALUES (:userId, :orderNumber, :status, :totalAmount, :address, NOW(6), NOW(6))"
				)
				.setParameter("userId", user.getId())
				.setParameter("orderNumber", orderNumber)
				.setParameter("status", OrderStatus.PENDING.name())
				.setParameter("totalAmount", 10000)
				.setParameter("address", "테스트 배송지")
				.executeUpdate();

			Long insertedId = ((Number) entityManager.createNativeQuery("SELECT LAST_INSERT_ID()")
				.getSingleResult()).longValue();
			Order insertedOrder = orderRepository.findById(insertedId).orElseThrow();

			String uniquePaymentId = "pay_conc_init_" + insertedId + "_" + UUID.randomUUID().toString().substring(0, 8);
			paymentRepository.saveAndFlush(
				Payment.builder()
					.order(insertedOrder)
					.paymentId(uniquePaymentId)
					.amount(10000)
					.status(PaymentStatus.READY)
					.build()
			);
			return insertedOrder;
		});

		this.testOrderId = order.getId();
	}

	@AfterEach
	void tearDown() {
		txTemplate.executeWithoutResult(status -> {
			if (testOrderId != null) {
				List<Refund> refunds = refundRepository.findAllByOrder_Id(testOrderId);
				if (!refunds.isEmpty()) {
					refundRepository.deleteAll(refunds);
				}
				paymentRepository.findByOrderId(testOrderId).ifPresent(paymentRepository::delete);
				orderRepository.findById(testOrderId).ifPresent(orderRepository::delete);
			}
			if (createdTestUserId != null) {
				userRepository.findById(createdTestUserId).ifPresent(userRepository::delete);
			}
		});
	}

	@Test
	@DisplayName("동일 orderId로 결제 확정 동시 요청 시 최종 PAID 및 G005 누수 없음")
	void confirmPayment_concurrent_samePaymentId() throws Exception {
		int threadCount = 10;
		String paymentId = "pay_conc_" + testOrderId + "_" + System.nanoTime();

		ConcurrencyResult result = runConcurrent(threadCount, () ->
			orderPaymentService.confirmPayment(testOrderId, paymentId)
		);

		assertThat(result.unexpectedErrorCount())
			.withFailMessage("예상치 못한 예외: %s", result.errors())
			.isZero();
		assertThat(result.successCount() + result.expectedRejectCount()).isEqualTo(threadCount);

		Order updatedOrder = orderRepository.findById(testOrderId).orElseThrow();
		assertThat(updatedOrder.getStatus()).isEqualTo(OrderStatus.PAID);
	}

	@Test
	@DisplayName("PAID 주문에 동시 환불 요청 시 최종 REFUNDED 및 환불 이력 1건 유지")
	void refundPayment_concurrent_onlyOnce() throws Exception {
		String paidPaymentId = "pay_conc_paid_" + testOrderId + "_" + System.nanoTime();
		orderPaymentService.confirmPayment(testOrderId, paidPaymentId);

		int threadCount = 8;
		ConcurrencyResult result = runConcurrent(threadCount, () ->
			orderPaymentService.refundPayment(testOrderId, "동시성 테스트 환불")
		);

		assertThat(result.unexpectedErrorCount())
			.withFailMessage("예상치 못한 예외: %s", result.errors())
			.isZero();
		assertThat(result.successCount()).isGreaterThanOrEqualTo(1);

		Order updatedOrder = orderRepository.findById(testOrderId).orElseThrow();
		assertThat(updatedOrder.getStatus()).isEqualTo(OrderStatus.REFUNDED);

		long refundCount = refundRepository.countByOrder_Id(testOrderId);
		System.out.println("DEBUG refundCount=" + refundCount
			+ ", success=" + result.successCount()
			+ ", reject=" + result.expectedRejectCount()
			+ ", errors=" + result.errors());

		assertThat(refundCount)
			.withFailMessage("actual refundCount=%s, errors=%s", refundCount, result.errors())
			.isEqualTo(1L);
	}

	private ConcurrencyResult runConcurrent(int threadCount, ThrowingRunnable task) throws Exception {
		ExecutorService pool = Executors.newFixedThreadPool(threadCount);
		CountDownLatch ready = new CountDownLatch(threadCount);
		CountDownLatch start = new CountDownLatch(1);
		CountDownLatch done = new CountDownLatch(threadCount);

		AtomicInteger success = new AtomicInteger();
		AtomicInteger expectedReject = new AtomicInteger();
		AtomicInteger unexpectedError = new AtomicInteger();
		List<Throwable> errors = new CopyOnWriteArrayList<>();

		try {
			for (int i = 0; i < threadCount; i++) {
				pool.submit(() -> {
					ready.countDown();
					try {
						start.await();
						task.run();
						success.incrementAndGet();
					} catch (IllegalStateException
							 | IllegalArgumentException
							 | DataIntegrityViolationException
							 | ObjectOptimisticLockingFailureException e) {
						expectedReject.incrementAndGet();
						errors.add(e);
					} catch (Throwable t) {
						unexpectedError.incrementAndGet();
						errors.add(t);
					} finally {
						done.countDown();
					}
				});
			}

			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();
			assertThat(done.await(15, TimeUnit.SECONDS)).isTrue();
		} finally {
			pool.shutdown();
			if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
				pool.shutdownNow();
			}
		}

		return new ConcurrencyResult(success.get(), expectedReject.get(), unexpectedError.get(), errors);
	}

	@FunctionalInterface
	private interface ThrowingRunnable {
		void run() throws Exception;
	}

	private record ConcurrencyResult(
		int successCount,
		int expectedRejectCount,
		int unexpectedErrorCount,
		List<Throwable> errors
	) {}
}