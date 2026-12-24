package com.realtimechat.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.payment.entity.PaymentWebhookLog;

public interface PaymentWebhookLogRepository extends JpaRepository<PaymentWebhookLog, Long> {
	boolean existsByWebhookId(String webhookId);
}