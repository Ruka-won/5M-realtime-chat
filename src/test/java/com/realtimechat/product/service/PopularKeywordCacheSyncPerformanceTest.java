package com.realtimechat.product.service;

import static org.assertj.core.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import jakarta.persistence.EntityManagerFactory;

/**
 * 인기 검색어 캐시 동기화 설정에 따른 동시 조회 성능을 측정하는 테스트입니다.
 * 캐시가 비어 있는 상태에서 동시 요청 시 DB 뭐리 실행 횟수, 전체 소요 시간, 평균 응답 시간 및 실패 횟수를 측정합니다.
 */
@Disabled("수동 성능 측정용")
@SpringBootTest(properties = {
	"spring.jpa.properties.hibernate.generate_statistics=true",
	"spring.jpa.show-sql=false"
})
public class PopularKeywordCacheSyncPerformanceTest {

	// 인기 검색어 조회 서비스
	@Autowired
	private PopularKeywordService popularKeywordService;

	// 인기 검색어 캐시 초기화를 위한 로컬 캐시 관리자
	@Autowired
	@Qualifier("localCacheManager")
	private CacheManager cacheManager;

	// Hibernate 쿼리 실행 통계 확인
	@Autowired
	private EntityManagerFactory entityManagerFactory;

	/**
	 * 스레드 개수별 인기 검색어 동시 조회 성능을 측정합니다
	 * 모든 스레드가 준비된 후 동시에 조회를 시작하도록 합니다
	 * @param threadCount 동시에 요청을 처리할 스레드 개수
	 * @throws InterruptedException 스레드 준비 및 요청 완료 대기 중 인터럽트 발생
	 */
	@ParameterizedTest(name = "스레드 {0}개")
	@ValueSource(ints = {10, 50, 100})
	@DisplayName("캐시 동기화 설정에 따른 인기 검색어 동시 조회 성능 측정")
	void measureCacheSyncPerformance(int threadCount) throws InterruptedException {
		// 인기 검색어 캐시 조회 및 존재 여부 확인
		Cache cache = cacheManager.getCache("popularKeywords");
		assertThat(cache).isNotNull();

		// Hibernate 통계 객체 조회
		Statistics statistics = entityManagerFactory
			.unwrap(SessionFactory.class)
			.getStatistics();

		// 최초 실행에 따른 초기화 비용을 줄이기 위한 사전 조회
		cache.clear();
		popularKeywordService.findPopularKeywords();

		// 기존 쿼리 실행 통계 초기화
		statistics.clear();

		// 캐시가 비어 있는 상태에서 성능을 측정하기 위해 기존 캐시 초기화
		cache.clear();

		// 동시에 요청을 처리할 스레드 풀 생성
		ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

		// 모든 스레드의 준비 여부 확인
		CountDownLatch readyLatch = new CountDownLatch(threadCount);

		// 모든 스레드의 동시 출발 신호
		CountDownLatch startLatch = new CountDownLatch(1);

		// 모든 요청의 완료 여부 확인
		CountDownLatch endLatch = new CountDownLatch(threadCount);

		// 실패한 요청 수 기록
		AtomicInteger failCount = new AtomicInteger();

		// 성공한 요청들의 응답 시간 합계 기록
		AtomicLong totalResponseTime = new AtomicLong();

		// 최초 요청 실패 원인 기록
		AtomicReference<Exception> firstFailure = new AtomicReference<>();

		try {
			for (int i = 0; i < threadCount; i++) {
				executorService.submit(() -> {
					try {
						// 스레드 준비 완료
						readyLatch.countDown();

						// 출발 신호가 올 때까지 대기
						startLatch.await();

						// 개별 요청 시간 측정 시작
						long requestStart = System.nanoTime();

						// 인기 검색어 조회
						popularKeywordService.findPopularKeywords();

						// 개별 요청 소요 시간 계산 및 누적
						long responseTime = System.nanoTime() - requestStart;
						totalResponseTime.addAndGet(responseTime);

					} catch (Exception e) {
						failCount.incrementAndGet();
						firstFailure.compareAndSet(null, e);

					} finally {
						// 개별 요청 완료
						endLatch.countDown();
					}
				});
			}

			// 모든 스레드가 준비될 때까지 최대 1분 대기
			boolean ready = readyLatch.await(1, TimeUnit.MINUTES);
			assertThat(ready).isTrue();

			// 전체 성능 측정 시작
			long start = System.nanoTime();

			// 모든 스레드 동시 출발
			startLatch.countDown();

			// 전체 요청이 완료될 때까지 최대 5분 대기
			boolean completed = endLatch.await(5, TimeUnit.MINUTES);

			// 전체 소요 시간 계산
			long elapsed = System.nanoTime() - start;

			// 전체 요청 완료 여부 검증
			assertThat(completed).isTrue();

			// 성공한 요청 수 계산
			int successCount = threadCount - failCount.get();

			// 성공한 요청의 평균 응답 시간 계산
			double averageResponseTime = successCount > 0
				? totalResponseTime.get() / (double)successCount / 1_000_000.0
				: 0;

			// 테스트 중 Hibernate 쿼리 실행 횟수 조회
			long queryCount = statistics.getQueryExecutionCount();

			// 테스트 결과 출력
			System.out.println("================================");
			System.out.println("스레드 개수: " + threadCount + "개");
			System.out.println("성공 요청 수: " + successCount + "건");
			System.out.println("실패 요청 수: " + failCount.get() + "건");
			System.out.println("DB 쿼리 실행 횟수: " + queryCount + "회");
			System.out.printf("전체 소요 시간: %.2fms%n", elapsed / 1_000_000.0);
			System.out.printf("평균 응답 시간: %.2fms%n", averageResponseTime);
			System.out.println("================================");

			// 요청 실패 시 최초 실패 원인 출력
			if (firstFailure.get() != null) {
				firstFailure.get().printStackTrace();
			}

			// 실패 횟수 검증
			assertThat(failCount.get()).isZero();

		} finally {
			executorService.shutdownNow();
		}
	}
}
