package com.realtimechat.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.user.dto.request.UserSignupRequest;
import com.realtimechat.user.dto.response.UserSignupResponse;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

	// 회원 정보 조회 및 저장
	private final UserRepository userRepository;

	// 비밀번호 해싱
	private final PasswordEncoder passwordEncoder;

	/**
	 * 회원가입 요청 정보를 이용하여 신규 회원을 등록합니다
	 * @param request 회원가입 요청 정보
	 * @return 가입한 회원의 회원번호를 담은 응답 DTO
	 * @throws IllegalArgumentException 이미 가입된 이메일인 경우
	 */
	@Transactional
	public UserSignupResponse createUser(UserSignupRequest request) {

		// 이미 가입된 이메일인지 확인
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new IllegalArgumentException("이미 가입된 이메일입니다.");
		}

		// 입력받은 비밀번호를 해싱하여 저장
		String encodedPassword = passwordEncoder.encode(request.getPassword());

		// 회원가입 요청 정보와 해싱된 비밀번호로 회원 객체 생성
		User user = User.builder()
			.email(request.getEmail())
			.password(encodedPassword)
			.name(request.getName())
			.phone(request.getPhone())
			.birthDate(request.getBirthDate())
			.build();

		// 회원 정보를 DB에 저장하고 저장된 회원 객체 반환받기
		User savedUser = userRepository.save(user);

		// 가입한 회원의 회원번호를 담은 응답 DTO 반환
		return new UserSignupResponse(savedUser.getId());
	}
}
