package com.realtimechat.common.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.realtimechat.admin.enums.AdminRole;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

/**
 * JWT 액세스 토큰 발급을 담당하는 클래스입니다.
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

	/**
	 * 성정 파일에서 주입받은 비밀키를 Base64로 디코딩하여
	 * JWT 서명에 사용할 키를 초기화합니다.
	 */
	@PostConstruct
	public void init() {
		byte[] bytes = Decoders.BASE64.decode(secretKey);

		this.key = Keys.hmacShaKeyFor(bytes);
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
}
