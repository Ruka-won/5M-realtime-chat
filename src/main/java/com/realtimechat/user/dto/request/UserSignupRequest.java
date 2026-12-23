package com.realtimechat.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UserSignupRequest {

	@NotBlank
	private String name;
	@NotBlank
	@Email
	private String email;
	@NotBlank
	@Size(min = 8)
	private String password;
	@NotBlank
	@Pattern(regexp = "^[0-9]{11}$")
	private String phone;
	@NotBlank
	@Pattern(regexp = "^[0-9]{6}$")
	private String birthDate;
}
