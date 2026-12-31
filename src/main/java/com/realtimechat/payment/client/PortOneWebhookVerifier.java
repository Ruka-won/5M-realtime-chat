package com.realtimechat.payment.client;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PortOneWebhookVerifier {

	private static final long MAX_AGE_SECONDS = 300L; // 5분 replay 방어

	private final byte[] signingKey;

	public PortOneWebhookVerifier(@Value("${portone.webhook.secret:}") String webhookSecret) {
		if (webhookSecret == null || webhookSecret.isBlank()) {
			this.signingKey = null;
		} else {
			String rawSecret = webhookSecret.startsWith("whsec_")
				? webhookSecret.substring("whsec_".length())
				: webhookSecret;
			this.signingKey = Base64.getDecoder().decode(rawSecret);
		}
	}

	public void verify(String webhookId, String timestamp, String signatureHeader, String rawBody) {
		if (signingKey == null) {
			throw new IllegalStateException("PORTONE_WEBHOOK_SECRET 설정이 누락되었습니다.");
		}
		if (webhookId == null || webhookId.isBlank()
			|| timestamp == null || timestamp.isBlank()
			|| signatureHeader == null || signatureHeader.isBlank()) {
			throw new SecurityException("필수 웹훅 헤더가 누락되었습니다.");
		}

		long epochSeconds = Long.parseLong(timestamp);
		long now = Instant.now().getEpochSecond();
		if (Math.abs(now - epochSeconds) > MAX_AGE_SECONDS) {
			throw new SecurityException("만료된 웹훅 타임스탬프입니다.");
		}

		String signedContent = webhookId + "." + timestamp + "." + rawBody;
		String expectedSignature = computeHmacSha256Base64(signedContent);

		boolean matched = false;
		for (String part : signatureHeader.split(" ")) {
			String candidate = part.startsWith("v1,") ? part.substring(3) : part;
			if (MessageDigest.isEqual(
				expectedSignature.getBytes(StandardCharsets.UTF_8),
				candidate.getBytes(StandardCharsets.UTF_8)
			)) {
				matched = true;
				break;
			}
		}

		if (!matched) {
			throw new SecurityException("PortOne 웹훅 서명 검증에 실패했습니다.");
		}
	}

	private String computeHmacSha256Base64(String content) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(signingKey, "HmacSHA256"));
			byte[] rawHmac = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(rawHmac);
		} catch (Exception e) {
			throw new IllegalStateException("웹훅 서명 계산 중 오류가 발생했습니다.", e);
		}
	}
}                                                                                                                                        