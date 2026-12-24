package com.realtimechat.common.exception;

import static com.realtimechat.common.exception.ErrorCode.*;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.realtimechat.common.response.ErrorResponse;
import com.realtimechat.common.response.FieldErrorDetail;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * 전역 예외 처리
 * 모든 컨트롤러에서 발생한 예외를 ErrorResponse 형식으로 변환해 응답한다.
 * 클라이언트 잘못(4xx)은 warn, 서버 잘못(5xx)은 error 로그를 남긴다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * 비즈니스 예외 처리
	 * 서비스에서 던진 BusinessException의 ErrorCode로 응답한다.
	 */
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusinessException(HttpServletRequest request, BusinessException e) {
		return handleClientError(request, e.getErrorCode(), null);
	}

	/**
	 * 상태 충돌/역전 예외 처리
	 * 취소·환불된 결제 재확인 등 현재 상태에서 허용되지 않는 요청을 warn 로그와 4xx로 응답한다.
	 */
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> handleIllegalStateException(
		HttpServletRequest request,
		IllegalStateException e) {
		log.warn("[{} {}] IllegalStateException: {}",
			request.getMethod(), request.getRequestURI(), e.getMessage());
		return handleClientError(request, INVALID_INPUT, null);
	}

	/**
	 * 요청 형식 오류 처리 - G001
	 * JSON 파싱 실패, 쿼리·경로 변수 타입 변환 실패, 필수 쿼리 누락
	 */
	@ExceptionHandler({
		HttpMessageNotReadableException.class,
		MethodArgumentTypeMismatchException.class,
		MissingServletRequestParameterException.class,
		HttpMediaTypeNotSupportedException.class
	})
	public ResponseEntity<ErrorResponse> handleRequestFormatException(HttpServletRequest request) {
		return handleClientError(request, REQUEST_FORMAT_INVALID, null);
	}

	/**
	 * 입력값 검증(@Valid) 실패 처리 - G002
	 * 검증에 실패한 필드 목록을 fieldError에 담는다.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationException(HttpServletRequest request,
		MethodArgumentNotValidException e) {
		List<FieldErrorDetail> fieldErrors = e.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(error -> new FieldErrorDetail(error.getField(), error.getDefaultMessage()))
			.toList();

		return handleClientError(request, INVALID_INPUT, fieldErrors);
	}

	/**
	 * 존재하지 않는 URL 요청 처리 - G003
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoResourceFoundException(HttpServletRequest request) {
		return handleClientError(request, REQUEST_URL_INVALID, null);
	}

	/**
	 * 지원하지 않는 HTTP 메서드 요청 처리 - G004
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotSupportedException(HttpServletRequest request) {
		return handleClientError(request, METHOD_NOT_ALLOWED, null);
	}

	/**
	 * 그 외 예상하지 못한 모든 예외 처리 - G005 (기본 예외)
	 * 응답에는 내부 정보를 숨기고, 원인은 스택 트레이스와 함께 error 로그로 남긴다.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleException(HttpServletRequest request, Exception e) {
		log.error("[{} {}] ErrorCode={}", request.getMethod(), request.getRequestURI(), INTERNAL_ERROR.getCode(), e);
		return buildResponse(INTERNAL_ERROR, null);
	}

	/**
	 * 클라이언트 잘못(4xx) 예외의 warn 로그를 남기고 응답을 만든다.
	 *
	 * @param request    요청 (로그에 메서드와 URI를 남기기 위해 사용)
	 * @param errorCode  응답할 에러 코드
	 * @param fieldError 검증 실패 필드 목록 (없으면 null)
	 * @return 에러 응답
	 */
	private ResponseEntity<ErrorResponse> handleClientError(HttpServletRequest request, ErrorCode errorCode,
		List<FieldErrorDetail> fieldError) {
		log.warn("[{} {}] ErrorCode={}", request.getMethod(), request.getRequestURI(), errorCode.getCode());
		return buildResponse(errorCode, fieldError);
	}

	/**
	 * ErrorCode의 HTTP 상태와 ErrorResponse로 응답을 만든다.
	 *
	 * @param errorCode  응답할 에러 코드
	 * @param fieldError 검증 실패 필드 목록 (없으면 null)
	 * @return 에러 응답
	 */
	private ResponseEntity<ErrorResponse> buildResponse(ErrorCode errorCode, List<FieldErrorDetail> fieldError) {
		return ResponseEntity
			.status(errorCode.getStatus())
			.body(ErrorResponse.from(errorCode, fieldError));
	}
}