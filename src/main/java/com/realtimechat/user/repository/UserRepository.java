package com.realtimechat.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	boolean existsByEmail(String email);
}
