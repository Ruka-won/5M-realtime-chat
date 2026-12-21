package com.realtimechat.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
