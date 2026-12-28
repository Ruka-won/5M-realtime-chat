package com.realtimechat.user.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	// 이메일 중복 확인
	boolean existsByEmail(String email);

	// 탈퇴하지 않은 회원을 이메일로 조회
	Optional<User> findByEmailAndDeletedAtIsNull(String email);

	// 탈퇴하지 않은 회원 목록을 페이지 단위로 조회
	Page<User> findAllByDeletedAtIsNull(Pageable pageable);

	// 탈퇴하지 않은 회원을 이름 또는 이메일로 검색
	Page<User> findAllByDeletedAtIsNullAndNameContainingOrDeletedAtIsNullAndEmailContaining(
		String name, String email, Pageable pageable);

	// 탈퇴하지 않은 회원을 ID로 조회
	Optional<User> findByIdAndDeletedAtIsNull(Long id);
}
