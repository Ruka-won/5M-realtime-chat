package com.realtimechat.common.response;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class PageResponse<T> {
	private final List<T> content;
	private final int currentPage;
	private final int pageSize;
	private final long totalElements;
	private final int totalPages;

	/**
	 * DTO로 변환된 Page를 PageResponse로 변환한다.
	 * 페이지 번호(0부터)에 1을 더해 currentPage로 사용한다.
	 * @param page DTO가 담긴 Page
	 * @return PageResponse 응답
	 * @param <T> 응답 DTO 타입
	 */
	public static <T> PageResponse<T> from(Page<T> page) {
		return new PageResponse<>(
			page.getContent(),
			page.getNumber() + 1,
			page.getSize(),
			page.getTotalElements(),
			page.getTotalPages()
		);
	}

	/**
	 * 엔티티 Page 항목마다 DTO로 변환한 뒤 PageResponse로 변환한다.
	 *
	 * @param page 엔티티 담아둠
	 * @param mapper 엔티티 하나를 DTO 하나로 바꾸는 함수
	 * @return PageResponse 응답
	 * @param <E> 변환 전 타입
	 * @param <T> 변환 후 타입
	 */
	public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
		return from(page.map(mapper));
	}
}
