package com.realtimechat.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.payment.entity.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {
}
