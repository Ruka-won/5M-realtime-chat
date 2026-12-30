package com.realtimechat.product.service;

import static org.assertj.core.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * 상품 검색 성능 측정 테스트입니다. (수동 실행용)
 * 스레드 N개가 1,000번의 "사과" 검색을 나눠 동시에 실행하고,
 * 모두 끝날 때까지 걸린 시간과 실패 수를 출력합니다.
 *
 * 실행 방법
 * 1. Docker MySQL 실행
 * 2. 테스트 데이터 준비: 상품 10만 개 ("사과" 포함 1,000개)
 * 3. application-local.yml에서 SQL 로그 끄기 (show-sql: false)
 * 4. 아래 @Disabled 줄을 주석 처리하고 실행
 * 5. 측정 후 @Disabled 주석을 다시 풀기
 *
 * DB 요청 수는 실행 전후로 SHOW GLOBAL STATUS LIKE 'Questions'; 값을 확인해 차이를 계산합니다.
 * 실행할 때마다 search_histories에 검색 기록이 1,000줄 저장됩니다.
 */
@Disabled("수동 성능 측정용: 로컬 MySQL과 테스트 데이터 10만 개 필요")
@SpringBootTest
class ProductSearchPerformanceTest {

	// 동시에 검색하는 유저 수
	private static final int USER_COUNT = 1000;

	@Autowired
	private ProductService productService;

	@ParameterizedTest(name = "스레드 {0}개")
	@ValueSource(ints = {10, 32, 100}) // 스레드 개수 10, 32, 100
	@DisplayName("1,000명이 같은 키워드로 동시에 상품 검색")
	void searchConcurrently(int threadCount) throws InterruptedException {
		Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id"));

		// 1. 준비 운동: 첫 호출은 연결 준비 때문에 느려서 측정에서 제외
		productService.getProducts(null, "사과", pageable);

		// 2. 스레드(창구 직원) threadCount개 준비
		ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
		// 1,000개 요청이 모두 끝났는지 세는 카운터
		CountDownLatch latch = new CountDownLatch(USER_COUNT);
		// 실패한 요청 수 (여러 스레드가 동시에 더해도 안전)
		AtomicInteger failCount = new AtomicInteger();

		// 3. 측정 시작: 요청 1,000개를 스레드들에게 나눠 맡김
		long start = System.currentTimeMillis();
		for (int i = 0; i < USER_COUNT; i++) {
			executorService.submit(() -> {
				try {
					productService.getProducts(null, "사과", pageable);
				} catch (Exception e) {
					failCount.incrementAndGet();
				} finally {
					latch.countDown();
				}
			});
		}

		// 4. 1,000개가 모두 끝날 때까지 기다린 뒤 시간 계산
		latch.await();
		long elapsed = System.currentTimeMillis() - start;
		executorService.shutdown();

		System.out.println("스레드 " + threadCount + "개 → 전체 걸린 시간: " + elapsed + "ms, 실패 수: " + failCount.get());
		assertThat(failCount.get()).isZero();
	}
}