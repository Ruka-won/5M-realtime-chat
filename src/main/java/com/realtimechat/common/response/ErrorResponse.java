package com.realtimechat.common.response;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.realtimechat.common.exception.ErrorCode;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorResponse {
	private final String code;
	private final String message;
	private final LocalDateTime timestamp;
	private final List<FieldErrorDetail> fieldError;

	public static ErrorResponse from(ErrorCode errorCode, List<FieldErrorDetail> fieldError) {
		return new ErrorResponse(
			errorCode.getCode(),
			errorCode.getMessage(),
			LocalDateTime.now(),
			fieldError
		);
	}
}
