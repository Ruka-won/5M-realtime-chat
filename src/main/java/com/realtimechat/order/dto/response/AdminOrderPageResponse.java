package com.realtimechat.order.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 관리자 주문 목록 페이지 응답이다. */
@Getter
@RequiredArgsConstructor
public class AdminOrderPageResponse {

	private final List<AdminOrderListResponse> content;
	private final int page;
	private final int size;
	private final long totalElements;
	private final int totalPages;
}