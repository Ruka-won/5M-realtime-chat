package com.realtimechat.product.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 상품 수정 응답이다. */
@Getter
@RequiredArgsConstructor
public class ProductUpdateResponse {

	private final Long productId;
}