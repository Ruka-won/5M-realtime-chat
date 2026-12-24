package com.realtimechat.user.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.common.response.PageResponse;
import com.realtimechat.common.security.JwtUtil;
import com.realtimechat.user.dto.request.UserLoginRequest;
import com.realtimechat.user.dto.request.UserSignupRequest;
import com.realtimechat.user.dto.response.UserListResponse;
import com.realtimechat.user.dto.response.UserLoginResponse;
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

	// 관리자 정보 조회
	private final AdminRepository adminRepository;

	// JWT 발급을 담당하는 유틸리티
	private final JwtUtil jwtUtil;

	/**
	 * 회원가입 요청 정보를 이용하여 신규 회원을 등록합니다
	 * @param request 회원가입 요청 정보
	 * @return 가입한 회원의 회원번호를 담은 응답 DTO
	 * @throws BusinessException 이미 가입된 이메일인 경우
	 */
	@Transactional
	public UserSignupResponse createUser(UserSignupRequest request) {

		// 이미 가입된 이메일인지 확인
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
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

	/**
	 * 회원의 이메일과 비밀번호를 검증하고 로그인을 처리합니다.
	 * @param request 로그인 요청 정보
	 * @return 액세스 토큰과 관리자 여부 및 권한을 담은 응답 DTO
	 * @throws BusinessException 이메일 또는 비밀번호가 올바르지 않은 경우
	 */
	public UserLoginResponse loginUser(UserLoginRequest request) {

		// 이메일로 탈퇴하지 않은 회원 조회
		User user = userRepository.findByEmailAndDeletedAtIsNull(request.getEmail())
			.orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));

		// 입력받은 비밀번호와 DB에 저장된 해시값 비교
		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new BusinessException(ErrorCode.LOGIN_FAILED);
		}

		// 일반 회원을 기본 권한으로 설정
		boolean isAdmin = false;
		AdminRole role = AdminRole.USER;

		// 회원번호로 삭제되지 않은 관리자 정보 조회
		Optional<Admin> optionalAdmin = adminRepository.findByUserIdAndDeletedAtIsNull(user.getId());

		// 관리자 정보가 존재하는지 확인
		if (optionalAdmin.isPresent()) {
			Admin admin = optionalAdmin.get();

			// 관리자 승인 상태 확인
			if (admin.getStatus() == AdminStatus.APPROVED) {

				// 일반 관리자 또는 슈퍼 관리자 권한인지 확인
				if (admin.getRole() == AdminRole.ADMIN || admin.getRole() == AdminRole.SUPER_ADMIN) {
					isAdmin = true;
					role = admin.getRole();
				}
			}
		}

		// 회원번호와 권한 정보를 이용하여 JWT 액세스 토큰 발급
		String accessToken = jwtUtil.createAccessToken(user.getId(), role);

		// 로그인 응답 DTO 반환
		return new UserLoginResponse(accessToken, isAdmin, role.name());
	}

	/**
	 * 검색 조건과 페이징 정보를 이용하여 회원 목록을 조회합니다.
	 * @param keyword 이름 또는 이메일 검색어
	 * @param pageable 페이징 정보
	 * @return 회원 목록과 페이징 정보를 담은 응답 DTO
	 */
	public PageResponse<UserListResponse> findUserList(String keyword, Pageable pageable) {

		// 검색어 유무에 따라 회원 목록 조회
		Page<User> userPage;
		if (keyword == null || keyword.isEmpty()) {
			userPage = userRepository.findAllByDeletedAtIsNull(pageable);
		} else {
			userPage = userRepository.findAllByDeletedAtIsNullAndNameContainingOrDeletedAtIsNullAndEmailContaining(
				keyword, keyword, pageable
			);
		}

		// 회원 응답 DTO를 담을 리스트 생성
		List<UserListResponse> userList = new ArrayList<>();

		for (User user : userPage.getContent()) {

			// 회원번호로 삭제되지 않은 관리자 정보 조회
			Optional<Admin> optionalAdmin = adminRepository.findByUserIdAndDeletedAtIsNull(user.getId());

			// 일반 회원을 기준으로 관리자 정보 및 권한 초기화
			Long adminId = null;
			AdminStatus adminStatus = null;
			AdminRole role = AdminRole.USER;

			// 관리자 정보가 존재하면 실제 관리자 정보로 변경
			if (optionalAdmin.isPresent()) {
				Admin admin = optionalAdmin.get();
				adminId = admin.getId();
				adminStatus = admin.getStatus();
				role = admin.getRole();
			}

			// 회원 정보와 관리자 정보를 담은 응답 DTO 생성
			UserListResponse response = new UserListResponse(
				user.getId(),
				user.getName(),
				user.getEmail(),
				adminId,
				adminStatus,
				role
			);

			// 생성한 응답 DTO를 리스트에 추가
			userList.add(response);
		}

		// 회원 응답 목록과 페이징 정보를 결합
		Page<UserListResponse> userListPage = new PageImpl<>(userList, pageable, userPage.getTotalElements());

		// 공통 페이지 응답 DTO 반환
		return PageResponse.from(userListPage);
	}
}
