package com.realtimechat.product.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 인기 검색어 응답입니다.
 */

@Getter
@RequiredArgsConstructor
public class PopularKeywordResponse {

	private final Integer rank;
	private final String keyword;
}
