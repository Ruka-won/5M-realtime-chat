package com.realtimechat.admin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.user.entity.User;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 서버를 시작할 때 최고 관리자(SUPER_ADMIN)가 없으면 환경 변수 값으로 만든다
 *
 * <p>환경 변수 ADMIN_SEED_EMAIL, ADMIN_SEED_PASSWORD가 없으면 아무것도 하지않는다
 * 최고 관리자가 이미 있으면 다시 만들지 않으므로 서버를 여러 번 켜도 한 명만 생긴다.</p>
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeedRunner implements ApplicationRunner {

	// 회원 테이블 필수 값
	private static final String SEED_NAME = "슈퍼 관리자";
	private static final String SEED_PHONE = "01000000000";
	private static final String SEED_BIRTH_DATE = "020101";

	private final AdminRepository adminRepository;
	private final EntityManager entityManager;
	private final PasswordEncoder passwordEncoder;

	@Value("${ADMIN_SEED_EMAIL:}")
	private String email;

	@Value("${ADMIN_SEED_PASSWORD:}")
	private String password;

	/**
	 * 최고 관리자 없을 때만 회원과 관리자를 함께 만든다
	 *
	 * @param args 서버 실행 인자 (사용 X)
	 */
	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (email.isBlank() || password.isBlank()) {
			log.warn("[관리자 시드] ADMIN_SEED_EMAIL, ADMIN_SEED_PASSWORD 환경 변수가 없어 최고 관리자를 만들지 않습니다.");
			return;
		}

		if (adminRepository.existsByRoleAndDeletedAtIsNull(AdminRole.SUPER_ADMIN)) {
			log.info("[관리자 시드] 최고 관리자가 이미 있어 건너뜁니다.");
			return;
		}

		// 최고 관리자용 회원 객체 만들기
		User user = User.builder()
			.email(email)
			.password(passwordEncoder.encode(password))
			.name(SEED_NAME)
			.phone(SEED_PHONE)
			.birthDate(SEED_BIRTH_DATE)
			.build();
		entityManager.persist(user);

		// 승인된 최고 관리자로 등록
		Admin admin = Admin.builder()
			.user(user)
			.status(AdminStatus.APPROVED)
			.role(AdminRole.SUPER_ADMIN)
			.build();
		adminRepository.save(admin);

		log.info("[관리자 시드] 최고 관리자를 만들었습니다. email={}", email);
	}

}
