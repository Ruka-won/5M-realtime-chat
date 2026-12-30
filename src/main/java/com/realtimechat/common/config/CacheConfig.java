package com.realtimechat.common.config;

import java.time.Duration;

import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * Redis 및 로컬 메모리 캐시 설정
 *
 * <p>캐시 데이터는 10분 뒤 자동으로 지워진다.
 * Redis에 문제가 생겨도 요청이 실패하지 않고 DB에서 가져온다.</p>
 */
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

	private static final Duration CACHE_TTL = Duration.ofMinutes(10);

	/**
	 * 모든 캐시에 공통으로 쓸 Redis 캐시 관리자를 만든다
	 *
	 * @param connectionFactory Redis 연결 정보 (yml의 host, port)
	 * @return TTL 10분이 적용된 캐시 관리자
	 */
	@Bean
	@Primary // Redis를 기본 캐시 관리자로 사용
	public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
		// 캐시 공통 규칙: 10분 뒤 만료, null은 저장하지 않음
		RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
			.entryTtl(CACHE_TTL)
			.disableCachingNullValues();

		return RedisCacheManager.builder(connectionFactory)
			.cacheDefaults(config)
			.build();
	}

	/**
	 * 인기 검색어 로컬 메모리 캐시를 설정합니다
	 * @return TTL 10분이 적용된 로컬 캐시 관리자
	 */
	@Bean
	public CaffeineCacheManager localCacheManager() {
		// 인기 검색어 캐시 관리자 생성
		CaffeineCacheManager cacheManager = new CaffeineCacheManager("popularKeywords");

		// 캐시 저장 후 10분이 지나면 만료
		cacheManager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(CACHE_TTL));

		// 캐시 관리자 반환
		return cacheManager;
	}

	/**
	 * Redis 캐시 에러가 나도 요청이 실패하지 않도록 에러 처리기를 등록한다
	 *
	 * @return 로그만 남기고 넘어가는 캐시 에러 처리기
	 */
	@Override
	public CacheErrorHandler errorHandler() {
		return new RedisCacheErrorHandler();
	}
}
