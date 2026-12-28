package com.realtimechat.user.entity;

import com.realtimechat.common.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 100)
	private String email;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, length = 30)
	private String name;

	@Column(nullable = false, columnDefinition = "char(11)")
	private String phone;

	@Column(nullable = false, columnDefinition = "char(6)")
	private String birthDate;

	@Builder
	private User(String email, String password, String name, String phone, String birthDate) {
		this.email = email;
		this.password = password;
		this.name = name;
		this.phone = phone;
		this.birthDate = birthDate;
	}
}
