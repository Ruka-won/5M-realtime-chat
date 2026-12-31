package com.realtimechat.payment.client;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("!local")
public class PortOneClient {

	private final RestClient restClient;
	private final String apiSecret;
	private final ObjectMapper objectMapper;

	public PortOneClient(
		@Value("${portone.api.base-url:https://api.portone.io}") String baseUrl,
		@Value("${portone.api.secret:}") String apiSecret,
		ObjectMapper objectMapper
	) {
		this.apiSecret = apiSecret;
		this.objectMapper = objectMapper;

		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(Duration.ofSeconds(3));
		requestFactory.setReadTimeout(Duration.ofSeconds(5));

		this.restClient = RestClient.builder()
			.baseUrl(baseUrl)
			.requestFactory(requestFactory)
			.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	public PortOnePaymentInfo getPayment(String paymentId) {
		validateApiSecret();

		PortOnePaymentResponse response = restClient.get()
			.uri("/payments/{paymentId}", paymentId)
			.header(HttpHeaders.AUTHORIZATION, "PortOne " + apiSecret)
			.retrieve()
			.onStatus(HttpStatusCode::isError, (req, res) -> {
				throw new IllegalStateException("PortOne 결제 단건 조회 실패: status=" + res.getStatusCode());
			})
			.body(PortOnePaymentResponse.class);

		if (response == null || response.amount() == null || response.amount().total() == null) {
			throw new IllegalStateException("PortOne 결제 응답이 비어 있습니다. paymentId=" + paymentId);
		}

		return new PortOnePaymentInfo(
			paymentId,
			response.status(),
			response.amount().total()
		);
	}

	public void cancelPayment(String paymentId, String reason) {
		validateApiSecret();
		String safeReason = (reason == null || reason.isBlank()) ? "환불 요청" : reason;

		restClient.post()
			.uri("/payments/{paymentId}/cancel", paymentId)
			.header(HttpHeaders.AUTHORIZATION, "PortOne " + apiSecret)
			.body(Map.of("reason", safeReason))
			.retrieve()
			.onStatus(HttpStatusCode::isError, (req, res) -> {
				throw new IllegalStateException("PortOne 결제 취소/환불 실패: status=" + res.getStatusCode());
			})
			.toBodilessEntity();
	}

	public String extractPaymentId(String rawBody) {
		try {
			PortOneWebhookPayload payload = objectMapper.readValue(rawBody, PortOneWebhookPayload.class);
			if (payload == null || payload.data() == null
				|| payload.data().paymentId() == null || payload.data().paymentId().isBlank()) {
				throw new IllegalArgumentException("웹훅 payload에 paymentId가 없습니다.");
			}
			return payload.data().paymentId();
		} catch (IllegalArgumentException e) {
			throw e;
		} catch (Exception e) {
			throw new IllegalArgumentException("웹훅 payload 파싱에 실패했습니다.", e);
		}
	}

	private void validateApiSecret() {
		if (apiSecret == null || apiSecret.isBlank()) {
			throw new IllegalStateException("PORTONE_API_SECRET 설정이 누락되었습니다.");
		}
	}

	public record PortOnePaymentInfo(
		String paymentId,
		String status,
		Integer amount
	) {}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record PortOnePaymentResponse(
		String status,
		PortOneAmount amount
	) {}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record PortOneAmount(
		Integer total
	) {}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record PortOneWebhookPayload(
		String type,
		PortOneWebhookData data
	) {}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record PortOneWebhookData(
		String paymentId
	) {}
}