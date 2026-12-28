package com.realtimechat.product.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.realtimechat.common.response.ApiResponse;
import com.realtimechat.product.dto.response.PopularKeywordResponse;
import com.realtimechat.product.service.PopularKeywordService;

import lombok.RequiredArgsConstructor;

/**
 * 인기 검색어 조회 API 입니다
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/search")
public class PopularKeywordController {

	private final PopularKeywordService popularKeywordService;

	/**
	 * 검색 횟수가 많은 순으로 인기 검색어 상위 10개를 조회합니다
	 *
	 * @return 200 OK와 순위, 검색어
	 */
	@GetMapping("/popular")
	public ResponseEntity<ApiResponse<List<PopularKeywordResponse>>> findPopularKeywords() {
		List<PopularKeywordResponse> responses = popularKeywordService.findPopularKeywords();
		return ResponseEntity.ok(ApiResponse.ok(responses));
	}
}
