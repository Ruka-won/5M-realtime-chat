package com.realtimechat.payment.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "payment_webhook_logs")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentWebhookLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 128)
	private String webhookId;

	@Column(nullable = false)
	private LocalDateTime processedAt;

	public PaymentWebhookLog(String webhookId) {
		this.webhookId = webhookId;
		this.processedAt = LocalDateTime.now();
	}
}