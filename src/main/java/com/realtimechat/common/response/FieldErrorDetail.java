package com.realtimechat.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class FieldErrorDetail {
	private final String name;
	private final String message;
}
