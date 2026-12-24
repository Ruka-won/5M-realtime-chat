package com.realtimechat.payment.client;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
@Primary
@Profile("local")
public class LocalFakePortOneClient extends PortOneClient {

	public LocalFakePortOneClient(ObjectMapper objectMapper) {
		super("http://localhost:8080", "local-fake-secret", objectMapper);
	}

	@Override
	public PortOnePaymentInfo getPayment(String paymentId) {
		// PaymentService의 금액 검증을 통과시키려면 DB 주문 금액과 같은 값으로 맞추세요.
		return new PortOnePaymentInfo(paymentId, "PAID", 10000);
	}

	@Override
	public void cancelPayment(String paymentId, String reason) {
		// 로컬 E2E 테스트 시 실제 포트원 취소 API 호출 생략
	}
}