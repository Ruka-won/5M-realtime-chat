package com.realtimechat.common.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.realtimechat.admin.enums.AdminRole;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * HTTP 요청의 JWT를 검증하고
 * Spring Security에 인증 정보를 등록하는 필터입니다.
 */
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

	// JWT 검증 및 정보 추출을 위한 객체
	private final JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {
		// 요청 헤더에서 인증 정보 추출
		String authorizationHeader = request.getHeader("Authorization");

		// JWT 인증 정보가 없으면 다음 필터로 전달
		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		// Bearer 접두어 제거
		String token = authorizationHeader.substring("Bearer ".length());

		// JWT 유효성 검증
		if (!jwtUtil.validateToken(token)) {
			SecurityContextHolder.clearContext();
			filterChain.doFilter(request, response);
			return;
		}

		Long userId;
		AdminRole role;

		// JWT에서 회원 번호와 권한 추출
		try {
			userId = jwtUtil.extractUserId(token);
			role = jwtUtil.extractRole(token);

			if (userId == null) {
				throw new IllegalArgumentException("JWT 회원 번호가 없습니다.");
			}
		} catch (JwtException | IllegalArgumentException e) {
			SecurityContextHolder.clearContext();
			filterChain.doFilter(request, response);
			return;
		}

		// 인증 객체 생성
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
			userId,
			null,
			List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
		);

		// 인증 정보 등록
		SecurityContextHolder.getContext().setAuthentication(authentication);

		// 다음 필터로 요청 전달
		filterChain.doFilter(request, response);
	}
}
