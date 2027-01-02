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
	LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "A001", "이메일 또는 비밀번호가 올바르지 않습니다."),
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "A002", "로그인이 필요합니다."),
	FORBIDDEN(HttpStatus.FORBIDDEN, "A003", "접근 권한이 없습니다."),

	// 사용자
	DUPLICATE_EMAIL(HttpStatus.CONFLICT, "U001", "이미 가입된 이메일입니다."),

	// 상품
	PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "P001", "상품을 찾을 수 없습니다."),
	PRODUCT_SOLD_OUT(HttpStatus.CONFLICT, "P002", "품절된 상품입니다."),
	PRODUCT_NOT_ON_SALE(HttpStatus.CONFLICT, "P003", "판매 중인 상품이 아닙니다."),
	PRODUCT_STOCK_NOT_ENOUGH(HttpStatus.CONFLICT, "P004", "상품 재고가 부족합니다."),

	// 장바구니
	CART_NOT_FOUND(HttpStatus.NOT_FOUND, "C001", "장바구니를 찾을 수 없습니다."),
	CART_EMPTY(HttpStatus.CONFLICT, "C002", "장바구니가 비어 있습니다."),
	CART_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "C003", "장바구니 상품을 찾을 수 없습니다."),

	// 주문
	ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "O001", "주문을 찾을 수 없습니다."),
	ORDER_STATUS_INVALID(HttpStatus.CONFLICT, "O002", "변경할 수 없는 주문 상태입니다."),

	// 결제

	// 관리자
	DUPLICATE_ADMIN_REQUEST(HttpStatus.CONFLICT, "M001", "이미 관리자 권한을 요청한 회원입니다."),
	ADMIN_REQUEST_NOT_FOUND(HttpStatus.NOT_FOUND, "M002", "관리자 권한 요청을 찾을 수 없습니다."),
	ADMIN_REQUEST_ALREADY_PROCESSED(HttpStatus.CONFLICT, "M003", "이미 처리된 관리자 권한 요청입니다."),
	INVALID_ADMIN_STATUS(HttpStatus.BAD_REQUEST, "M004", "승인(APPROVED) 또는 거부(REJECTED)만 선택할 수 있습니다."),
	REJECT_REASON_REQUIRED(HttpStatus.BAD_REQUEST, "M005", "거부 사유를 입력해 주세요."),
	NOT_ADMIN(HttpStatus.NOT_FOUND, "M006", "관리자가 아닌 회원입니다."),
	CANNOT_RELEASE_SUPER_ADMIN(HttpStatus.BAD_REQUEST, "M007", "최고 관리자는 해제할 수 없습니다."),
	RELEASED_ADMIN_REQUEST(HttpStatus.CONFLICT, "M008", "관리자 권한이 해제된 회원은 다시 요청할 수 없습니다."),
	INVALID_DASHBOARD_PERIOD(HttpStatus.BAD_REQUEST, "M009", "시작일이 종료일보다 늦습니다."),
	SEARCH_HISTORY_NOT_FOUND(HttpStatus.NOT_FOUND, "M010", "삭제할 검색 기록이 없습니다.");

	private final HttpStatus status;
	private final String code;
	private final String message;
}
