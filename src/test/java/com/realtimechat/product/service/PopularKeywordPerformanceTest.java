package com.realtimechat.product.service;

import static org.assertj.core.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 인기 검색어 조회 성능을 측정하는 테스트입니다.
 * 스레드 개수에 따른 전체 요청 처리 시간과 실패 횟수를 측정합니다
 */
@Disabled("수동 성능 측정용")
@SpringBootTest
public class PopularKeywordPerformanceTest {

	// 전체 요청 수
	private static final int USER_COUNT = 1000;

	@Autowired
	private PopularKeywordService popularKeywordService;

	/**
	 * 스레드 개수별 인기 검색어 동시 조회 성능을 측정합니다
	 * @param threadCount 요청을 처리할 스레드 개수
	 * @throws InterruptedException 요청 완료 대기 중 인터럽트 발생
	 */
	@ParameterizedTest(name = "스레드 {0}개")
	@ValueSource(ints = {10, 50, 100})
	@DisplayName("인기 검색어 동시 조회 성능 측정")
	void searchConcurrently(int threadCount) throws InterruptedException {
		// 성능 측정 전 미리 한 번 호출
		popularKeywordService.findPopularKeywords();

		// 동시에 요청을 처리할 스레드 생성
		ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

		// 전체 요청의 완료 여부 확인
		CountDownLatch latch = new CountDownLatch(USER_COUNT);

		// 실패한 요청 수 기록
		AtomicInteger failCount = new AtomicInteger();

		// 성능 측정 시작
		long start = System.currentTimeMillis();
		for (int i = 0; i < USER_COUNT; i++) {
			executorService.submit(() -> {
				try {
					popularKeywordService.findPopularKeywords();
				} catch (Exception e) {
					failCount.incrementAndGet();
				} finally {
					latch.countDown();
				}
			});
		}
		try {
			// 전체 요청이 완료될 때까지 최대 5분 대기
			boolean completed = latch.await(5, TimeUnit.MINUTES);
			// 전체 소요 시간 계산
			long elapsed = System.currentTimeMillis() - start;

			// 테스트 결과 출력
			System.out.println("스레드 " + threadCount + "개 -> 전체 걸린 시간: "
				+ elapsed + "ms, 실패 수: " + failCount.get());

			// 전체 요청 완료 여부 및 실패 횟수 검증
			assertThat(completed).isTrue();
			assertThat(failCount.get()).isZero();
		} finally {
			executorService.shutdownNow();
		}
	}
}
