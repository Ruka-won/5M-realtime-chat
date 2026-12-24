package com.realtimechat.common.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.realtimechat.admin.enums.AdminRole;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

/**
 * JWT 액세스 토큰 발급, 검증 및 정보 추출을 담당하는 클래스입니다.
 */
@Component
public class JwtUtil {

	// 액세스 토큰 유효 시간 60분
	private static final long TOKEN_TIME = 60 * 60 * 1000L;

	// 설정 파일에서 JWT 비밀키 주입
	@Value("${jwt.secret.key}")
	private String secretKey;

	// JWT 서명에 사용할 키
	private SecretKey key;

	// JWT 검증에 사용할 객체
	private JwtParser parser;

	/**
	 * 설정 파일에서 주입받은 비밀키를 Base64로 디코딩하여
	 * JWT 서명에 사용할 키와 검증 객체를 초기화합니다.
	 */
	@PostConstruct
	public void init() {
		byte[] bytes = Decoders.BASE64.decode(secretKey);

		this.key = Keys.hmacShaKeyFor(bytes);

		this.parser = Jwts.parser()
			.verifyWith(this.key)
			.build();
	}

	/**
	 * 회원번호와 권한 정보를 담은 JWT 액세스 토큰을 발급합니다
	 * @param userId 회원번호
	 * @param role 회원 권한
	 * @return 발급된 JWT 액세스 토큰
	 */
	public String createAccessToken(Long userId, AdminRole role) {

		// 토큰 발급 시각 및 만료 시각 설정
		Date now = new Date();
		Date expiration = new Date(now.getTime() + TOKEN_TIME);

		// 회원번호와 권한 정보를 담아 JWT 생성 및 서명
		return Jwts.builder()
			.claim("userId", userId)
			.claim("role", role)
			.issuedAt(now)
			.expiration(expiration)
			.signWith(key, Jwts.SIG.HS256)
			.compact();
	}

	/**
	 * JWT 액세스 토큰의 유효성을 검증합니다
	 * @param token 검증할 JWT 토큰
	 * @return 토큰 검증 성공 여부
	 */
	public boolean validateToken(String token) {
		// 토큰 존재 여부 확인
		if (token == null || token.isBlank()) {
			return false;
		}

		// 토큰의 형식, 서명 및 만료 시간 검증
		try {
			parser.parseSignedClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	/**
	 * JWT 토큰에 포함된 모든 Claims를 추출합니다
	 * @param token JWT 토큰
	 * @return 토큰에 포함된 Claims
	 */
	private Claims extractAllClaims(String token) {
		return parser.parseSignedClaims(token).getPayload();
	}

	/**
	 * JWT 토큰에서 회원 번호를 추출합니다
	 * @param token JWT 토큰
	 * @return 회원 번호
	 */
	public Long extractUserId(String token) {
		return extractAllClaims(token).get("userId", Long.class);
	}

	/**
	 * JWT 토큰에서 회원 권한을 추출합니다
	 * @param token JWT 토큰
	 * @return 회원 권한
	 */
	public AdminRole extractRole(String token) {
		String role = extractAllClaims(token).get("role", String.class);

		// 권한 정보 존재 여부 확인
		if (role == null) {
			throw new IllegalArgumentException("JWT 권한 정보가 없습니다.");
		}
		return AdminRole.valueOf(role);
	}
}
