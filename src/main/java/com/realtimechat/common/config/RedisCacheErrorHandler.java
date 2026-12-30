package com.realtimechat.common.config;

import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

import lombok.extern.slf4j.Slf4j;

/**
 * Redis 캐시에서 에러가 나도 요청이 실패하지 않게 한다
 *
 * <p>캐시 조회에 실패하면 캐시가 없는 것으로 보고 DB에서 가져온다.</p>
 */
@Slf4j
public class RedisCacheErrorHandler implements CacheErrorHandler {

	@Override
	public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
		log.warn("[캐시] 조회 실패, DB에서 가져옵니다. cache={}, key={}, 원인={}", cache.getName(), key, exception.getMessage());
	}

	@Override
	public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
		log.warn("[캐시] 저장 실패. cache={}, key={}, 원인={}", cache.getName(), key, exception.getMessage());
	}

	@Override
	public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
		log.warn("[캐시] 삭제 실패. cache={}, key={}, 원인={}", cache.getName(), key, exception.getMessage());
	}

	@Override
	public void handleCacheClearError(RuntimeException exception, Cache cache) {
		log.warn("[캐시] 전체 삭제 실패. cache={}, 원인={}", cache.getName(), exception.getMessage());
	}
}
