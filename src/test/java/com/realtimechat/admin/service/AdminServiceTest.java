package com.realtimechat.admin.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.realtimechat.admin.dto.request.AdminStatusUpdateRequest;
import com.realtimechat.admin.dto.response.AdminCreateResponse;
import com.realtimechat.admin.dto.response.AdminStatusUpdateResponse;
import com.realtimechat.admin.entity.Admin;
import com.realtimechat.admin.enums.AdminRole;
import com.realtimechat.admin.enums.AdminStatus;
import com.realtimechat.admin.repository.AdminRepository;
import com.realtimechat.common.exception.BusinessException;
import com.realtimechat.common.exception.ErrorCode;
import com.realtimechat.user.entity.User;
import com.realtimechat.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

	// 가짜 Repository (DB 없이 원하는 결과를 돌려줌)
	@Mock
	private AdminRepository adminRepository;

	@Mock
	private UserRepository userRepository;

	// 가짜 Repository를 넣어서 만든 진짜 서비스
	@InjectMocks
	private AdminService adminService;

	private User createUser() {
		return User.builder()
			.email("apple@mail.com")
			.password("encoded")
			.name("사과")
			.phone("01012345678")
			.birthDate("990101")
			.build();
	}

	private Admin createAdmin(User user, AdminStatus status) {
		return Admin.builder()
			.user(user)
			.status(status)
			.role(AdminRole.USER)
			.build();
	}

	// 요청 DTO에 setter가 없어서 테스트에서만 필드 값을 직접 넣음
	private AdminStatusUpdateRequest createRequest(AdminStatus status, String reason) {
		AdminStatusUpdateRequest request = new AdminStatusUpdateRequest();
		ReflectionTestUtils.setField(request, "status", status);
		ReflectionTestUtils.setField(request, "reason", reason);
		return request;
	}

	// ===== 관리자 권한 요청 =====

	@Test
	@DisplayName("로그인하지 않으면 권한 요청 시 A002")
	void createAdmin_notLogin() {
		assertThatThrownBy(() -> adminService.createAdmin(null))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.UNAUTHORIZED);
	}

	@Test
	@DisplayName("처음 요청하면 PENDING · USER로 저장")
	void createAdmin_first() {
		given(userRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(createUser()));
		given(adminRepository.findByUserId(1L)).willReturn(Optional.empty());
		given(adminRepository.save(any(Admin.class))).willAnswer(invocation -> invocation.getArgument(0));

		AdminCreateResponse response = adminService.createAdmin(1L);

		assertThat(response.getStatus()).isEqualTo(AdminStatus.PENDING);
		assertThat(response.getRole()).isEqualTo(AdminRole.USER);
	}

	@Test
	@DisplayName("거부된 회원이 다시 요청하면 PENDING, 거부 사유는 유지")
	void createAdmin_reRequest() {
		User user = createUser();
		Admin admin = createAdmin(user, AdminStatus.PENDING);
		admin.reject("사업자 등록증 미제출");
		given(userRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(user));
		given(adminRepository.findByUserId(1L)).willReturn(Optional.of(admin));

		AdminCreateResponse response = adminService.createAdmin(1L);

		assertThat(response.getStatus()).isEqualTo(AdminStatus.PENDING);
		assertThat(admin.getRejectReason()).isEqualTo("사업자 등록증 미제출");
	}

	@Test
	@DisplayName("승인 대기 중에 또 요청하면 M001")
	void createAdmin_duplicate() {
		User user = createUser();
		given(userRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(user));
		given(adminRepository.findByUserId(1L)).willReturn(Optional.of(createAdmin(user, AdminStatus.PENDING)));

		assertThatThrownBy(() -> adminService.createAdmin(1L))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.DUPLICATE_ADMIN_REQUEST);
	}

	// ===== 관리자 승인 · 거부 =====

	@Test
	@DisplayName("로그인하지 않으면 승인 · 거부 시 A002")
	void updateAdminStatus_notLogin() {
		AdminStatusUpdateRequest request = createRequest(AdminStatus.APPROVED, null);

		assertThatThrownBy(() -> adminService.updateAdminStatus(null, 2L, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.UNAUTHORIZED);
	}

	@Test
	@DisplayName("권한 요청이 없는 회원이면 M002")
	void updateAdminStatus_notFound() {
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L)).willReturn(Optional.empty());
		AdminStatusUpdateRequest request = createRequest(AdminStatus.APPROVED, null);

		assertThatThrownBy(() -> adminService.updateAdminStatus(1L, 2L, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.ADMIN_REQUEST_NOT_FOUND);
	}

	@Test
	@DisplayName("이미 관리자(APPROVED)면 M003")
	void updateAdminStatus_alreadyApproved() {
		Admin admin = createAdmin(createUser(), AdminStatus.PENDING);
		admin.approve();
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L)).willReturn(Optional.of(admin));
		AdminStatusUpdateRequest request = createRequest(AdminStatus.REJECTED, "사유");

		assertThatThrownBy(() -> adminService.updateAdminStatus(1L, 2L, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.ADMIN_REQUEST_ALREADY_PROCESSED);
	}

	@Test
	@DisplayName("PENDING으로 바꾸라는 요청이면 M004")
	void updateAdminStatus_invalidStatus() {
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L))
			.willReturn(Optional.of(createAdmin(createUser(), AdminStatus.PENDING)));
		AdminStatusUpdateRequest request = createRequest(AdminStatus.PENDING, null);

		assertThatThrownBy(() -> adminService.updateAdminStatus(1L, 2L, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.INVALID_ADMIN_STATUS);
	}

	@Test
	@DisplayName("거부 사유 없이 거부하면 M005")
	void updateAdminStatus_noReason() {
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L))
			.willReturn(Optional.of(createAdmin(createUser(), AdminStatus.PENDING)));
		AdminStatusUpdateRequest request = createRequest(AdminStatus.REJECTED, "  ");

		assertThatThrownBy(() -> adminService.updateAdminStatus(1L, 2L, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.REJECT_REASON_REQUIRED);
	}

	@Test
	@DisplayName("거부하면 REJECTED · USER, 거부 사유 저장, adminId 없음")
	void updateAdminStatus_reject() {
		Admin admin = createAdmin(createUser(), AdminStatus.PENDING);
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L)).willReturn(Optional.of(admin));
		AdminStatusUpdateRequest request = createRequest(AdminStatus.REJECTED, " 사업자 등록증 미제출 ");

		AdminStatusUpdateResponse response = adminService.updateAdminStatus(1L, 2L, request);

		assertThat(response.getStatus()).isEqualTo(AdminStatus.REJECTED);
		assertThat(response.getRole()).isEqualTo(AdminRole.USER);
		assertThat(response.getAdminId()).isNull();
		assertThat(admin.getRejectReason()).isEqualTo("사업자 등록증 미제출");
	}

	@Test
	@DisplayName("거부된 회원도 승인 가능, 승인하면 APPROVED · ADMIN, 거부 사유 지움")
	void updateAdminStatus_approveRejected() {
		Admin admin = createAdmin(createUser(), AdminStatus.PENDING);
		admin.reject("사업자 등록증 미제출");
		ReflectionTestUtils.setField(admin, "id", 5L);
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L)).willReturn(Optional.of(admin));
		AdminStatusUpdateRequest request = createRequest(AdminStatus.APPROVED, null);

		AdminStatusUpdateResponse response = adminService.updateAdminStatus(1L, 2L, request);

		assertThat(response.getStatus()).isEqualTo(AdminStatus.APPROVED);
		assertThat(response.getRole()).isEqualTo(AdminRole.ADMIN);
		assertThat(response.getAdminId()).isEqualTo(5L);
		assertThat(admin.getRejectReason()).isNull();
	}

	@Test
	@DisplayName("관리자 권한이 해제된 회원이 다시 요청하면 M008")
	void createAdmin_released() {
		User user = createUser();
		Admin admin = createAdmin(user, AdminStatus.PENDING);
		admin.approve();
		admin.release();
		given(userRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(user));
		given(adminRepository.findByUserId(1L)).willReturn(Optional.of(admin));

		assertThatThrownBy(() -> adminService.createAdmin(1L))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.RELEASED_ADMIN_REQUEST);
	}

	@Test
	@DisplayName("RELEASED로 바꾸라는 요청이면 M004")
	void updateAdminStatus_releasedStatus() {
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L))
			.willReturn(Optional.of(createAdmin(createUser(), AdminStatus.PENDING)));
		AdminStatusUpdateRequest request = createRequest(AdminStatus.RELEASED, null);

		assertThatThrownBy(() -> adminService.updateAdminStatus(1L, 2L, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.INVALID_ADMIN_STATUS);
	}

	// ===== 관리자 해제 =====

	@Test
	@DisplayName("관리자를 해제하면 RELEASED, USER로 바뀌고 소프트 삭제")
	void releaseAdmin_success() {
		Admin admin = createAdmin(createUser(), AdminStatus.PENDING);
		admin.approve();
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L)).willReturn(Optional.of(admin));

		adminService.releaseAdmin(2L);

		assertThat(admin.getStatus()).isEqualTo(AdminStatus.RELEASED);
		assertThat(admin.getRole()).isEqualTo(AdminRole.USER);
		assertThat(admin.isDeleted()).isTrue();
	}

	@Test
	@DisplayName("관리자 정보가 없거나 이미 해제된 회원이면 M006")
	void releaseAdmin_notFound() {
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> adminService.releaseAdmin(2L))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.NOT_ADMIN);
	}

	@Test
	@DisplayName("승인 대기 중인 회원을 해제하면 M006")
	void releaseAdmin_pending() {
		given(adminRepository.findByUserIdAndDeletedAtIsNull(2L))
			.willReturn(Optional.of(createAdmin(createUser(), AdminStatus.PENDING)));

		assertThatThrownBy(() -> adminService.releaseAdmin(2L))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.NOT_ADMIN);
	}

	@Test
	@DisplayName("해제 대상이 최고 관리자면 M007")
	void releaseAdmin_superAdmin() {
		Admin superAdmin = Admin.builder()
			.user(createUser())
			.status(AdminStatus.APPROVED)
			.role(AdminRole.SUPER_ADMIN)
			.build();
		given(adminRepository.findByUserIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(superAdmin));

		assertThatThrownBy(() -> adminService.releaseAdmin(1L))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.CANNOT_RELEASE_SUPER_ADMIN);
	}
}