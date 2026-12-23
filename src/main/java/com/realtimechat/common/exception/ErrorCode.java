package com.realtimechat.common.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
	// 공통
	REQUEST_FORMAT_INVALID(HttpStatus.BAD_REQUEST, "G001", "요청 형식이 잘못되었습니다."),
	INVALID_INPUT(HttpStatus.BAD_REQUEST, "G002", "입력값 검증에 실패하였습니다."),
	REQUEST_URL_INVALID(HttpStatus.NOT_FOUND, "G003", "URL 경로가 잘못되었습니다."),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "G004", "HTTP 메서드가 잘못되었습니다."),
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "G005", "서버 내부 오류입니다."),

	// 인증 + 인가

	// 사용자

	// 상품
	PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "P001", "상품을 찾을 수 없습니다."),
	// 장바구니

	// 주문

	// 결제

	// 관리자
	;

	private final HttpStatus status;
	private final String code;
	private final String message;

}
