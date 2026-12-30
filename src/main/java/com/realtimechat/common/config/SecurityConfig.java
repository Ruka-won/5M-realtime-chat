package com.realtimechat.common.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.ErrorResponse;
import com.realtimechat.common.security.JwtFilter;
import com.realtimechat.common.security.JwtUtil;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

/**
 * JWT 인증 필터와 API별 접근 권한을 설정하고
 * 인증 및 인가 실패에 대한 공통 예외 처리를 담당하는 클래스입니다
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	// 공통 에러 응답을 JSON으로 변환하는 객체
	private final ObjectMapper objectMapper;

	// JWT 검증 및 정보 추출을 위한 객체
	private final JwtUtil jwtUtil;

	/**
	 * JWT 기반 인증 및 인가를 위한 보안 필터 체인을 설정합니다
	 * @param http 보안 설정 객체
	 * @return 설정된 보안 필터 체인
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			// 세션을 사용하지 않는 JWT 기반 인증 설정
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			// JWT 인증 필터 등록
			.addFilterBefore(new JwtFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class)
			// 인증 및 인가 실패 처리
			.exceptionHandling(exception -> exception
				.authenticationEntryPoint((request, response, authException) -> {
					response.setHeader("WWW-Authenticate", "Bearer");
					writeError(response, ErrorCode.UNAUTHORIZED);
				})
				.accessDeniedHandler((request, response, accessDeniedException) ->
					writeError(response, ErrorCode.FORBIDDEN))
			)
			.authorizeHttpRequests(auth -> auth
				// 회원가입 및 로그인 허용
				.requestMatchers(HttpMethod.POST, "/auth/signup", "/auth/login").permitAll()
				// 상품 조회 및 인기 검색어 조회 허용
				.requestMatchers(HttpMethod.GET, "/products", "/products/*", "/search/popular").permitAll()
				// 서버 상태 확인 허용
				.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
				// 프론트엔드 정적 리소스 접근 허용
				.requestMatchers(HttpMethod.GET, "/", "/*.html", "/css/**", "/js/**").permitAll()
				.requestMatchers(HttpMethod.POST, "/payments/webhook").permitAll()
				.requestMatchers(
					HttpMethod.POST,
					"/payments/confirm",
					"/orders/*/cancel",
					"/orders/*/refunds"
				).authenticated()
				// 관리자 권한 신청은 로그인 회원에게 허용
				.requestMatchers(HttpMethod.POST, "/users/me/admin-request").authenticated()
				// 관리자 권한 승인 및 거부는 최고 관리자만 허용
				.requestMatchers(HttpMethod.PATCH, "/admin/users/*/admin-status").hasRole("SUPER_ADMIN")
				// 관리자 해제는 최고 관리자만 허용
				.requestMatchers(HttpMethod.DELETE, "/admin/users/*/admin").hasRole("SUPER_ADMIN")
				// 나머지 관리자 API 접근 권한 제한
				.requestMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
				.anyRequest().authenticated()
			);
		return http.build();
	}

	/**
	 * 인증 및 인가 실패 시 공통 에러 응답을 JSON 형식으로 작성합니다
	 * @param response HTTP 응답 객체
	 * @param errorCode 응답할 에러 코드
	 * @throws IOException 응답 작성 중 입출력 오류 발생
	 */
	private void writeError(HttpServletResponse response, ErrorCode errorCode) throws IOException {
		response.setStatus(errorCode.getStatus().value());
		response.setContentType("application/json;charset=UTF-8");
		response.getWriter().write(
			objectMapper.writeValueAsString(ErrorResponse.from(errorCode, null))
		);
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}