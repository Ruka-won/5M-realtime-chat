package com.realtimechat.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.admin.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
