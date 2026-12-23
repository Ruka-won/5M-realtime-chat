package com.realtimechat.common.response;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

/**
 * 공통 성공 응답
 * null인 필드(message, data)는 JSON에서 제외된다.
 *
 * @param <T> data에 담을 응답 DTO 타입
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

	private final int status;
	private final String message;
	private final T data;

	private ApiResponse(HttpStatus status, String message, T data) {
		this.status = status.value();
		this.message = message;
		this.data = data;
	}

	// ==== 200 OK ====

	/**
	 * 200 OK 응답을 message와 data로 생성한다.
	 *
	 * @param message 성공 메시지
	 * @param data    응답 데이터
	 * @return status, message, data를 담은 응답
	 */
	public static <T> ApiResponse<T> ok(String message, T data) {
		return new ApiResponse<>(HttpStatus.OK, message, data);
	}

	/**
	 * 200 OK 응답을 data만으로 생성한다.
	 *
	 * @param data 응답 데이터
	 * @return status, data를 담은 응답
	 */
	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(HttpStatus.OK, null, data);
	}

	/**
	 * 200 OK 응답을 message만으로 생성한다.
	 *
	 * @param message 성공 메시지
	 * @return status, message를 담은 응답
	 */
	public static ApiResponse<Void> okMessage(String message) {
		return new ApiResponse<>(HttpStatus.OK, message, null);
	}

	// ==== 201 Created ====

	/**
	 * 201 Created 응답을 message와 data로 생성한다.
	 *
	 * @param message 성공 메시지
	 * @param data    생성 결과 데이터
	 * @return status, message, data를 담은 응답
	 */
	public static <T> ApiResponse<T> created(String message, T data) {
		return new ApiResponse<>(HttpStatus.CREATED, message, data);
	}

	/**
	 * 201 Created 응답을 data만으로 생성한다.
	 *
	 * @param data 생성 결과 데이터
	 * @return status, data를 담은 응답
	 */
	public static <T> ApiResponse<T> created(T data) {
		return new ApiResponse<>(HttpStatus.CREATED, null, data);
	}
}