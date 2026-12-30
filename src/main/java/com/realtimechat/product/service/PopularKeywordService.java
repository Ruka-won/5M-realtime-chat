package com.realtimechat.product.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.product.dto.response.PopularKeywordResponse;
import com.realtimechat.product.repository.SearchHistoryRepository;

import lombok.RequiredArgsConstructor;

/**
 * 인기 검색어 조회를 처리 합니다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PopularKeywordService {

	// 인기 검색어로 보여 줄 개수
	private static final int POPULAR_KEYWORD_SIZE = 10;

	private final SearchHistoryRepository searchHistoryRepository;

	/**
	 * 검색 횟수가 많은 순으로 상위 10개 검색어 조회
	 *
	 * @return 순위, 검색어 목록
	 */
	@Cacheable(
		cacheNames = "popularKeywords",
		cacheManager = "localCacheManager",
		sync = true
	)
	public List<PopularKeywordResponse> findPopularKeywords() {

		// 1. 첫 번째 페이지(0)에서 10개만 가져오기(횟수 정렬이 끝난 페이지의 첫번 째 페이지의 TOP 10)
		PageRequest topTen = PageRequest.of(0, POPULAR_KEYWORD_SIZE);
		List<String> keywords = searchHistoryRepository.findPopularKeywords(topTen);

		// 2. 순위(1부터)를 붙여 응답 DTO로 변환
		List<PopularKeywordResponse> responses = new ArrayList<>();
		for (int i = 0; i < keywords.size(); i++) {
			responses.add(new PopularKeywordResponse(i + 1, keywords.get(i)));
		}

		// 3. 결과 반환
		return responses;

	}
}
