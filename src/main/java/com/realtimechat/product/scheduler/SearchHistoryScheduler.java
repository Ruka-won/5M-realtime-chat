package com.realtimechat.product.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.realtimechat.product.service.SearchHistoryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 검색 기록 자동 삭제를 담당하는 스케줄러입니다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SearchHistoryScheduler {

	private final SearchHistoryService searchHistoryService;

	/**
	 * 매일 새벽 4시(한국 시간)에 보관 기간이 지난 검색 기록을 삭제합니다.
	 */
	@Scheduled(cron = "0 0 4 * * *", zone = "Asia/Seoul")
	public void deleteOldSearchHistories() {
		int deletedCount = searchHistoryService.deleteOldSearchHistories();
		log.info("검색 기록 삭제 완료: {}건", deletedCount);
	}
}
