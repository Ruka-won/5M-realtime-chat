package com.realtimechat.order.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.order.entity.Order;
import com.realtimechat.order.enums.OrderStatus;

import jakarta.persistence.LockModeType;

/** 주문 리포지토리이다. */
public interface OrderRepository extends JpaRepository<Order, Long> {

	/**
	 * 내 주문 목록을 조회한다.
	 *
	 * @param userId 회원 ID
	 * @param pageable 페이지 정보
	 * @return 주문 페이지
	 */
	Page<Order> findAllByUserIdAndDeletedAtIsNull(Long userId, Pageable pageable);

	/**
	 * 내 주문을 조회한다.
	 *
	 * @param id 주문 ID
	 * @param userId 회원 ID
	 * @return 주문
	 */
	Optional<Order> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);

	/**
	 * 주문을 조회한다.
	 *
	 * @param id 주문 ID
	 * @return 주문
	 */
	Optional<Order> findByIdAndDeletedAtIsNull(Long id);

	/**
	 * 관리자 주문 목록을 조회한다.
	 *
	 * @param keyword 검색어
	 * @param status 주문 상태
	 * @param pageable 페이지 정보
	 * @return 주문 페이지
	 */
	@Query("""
		select o from Order o
		left join o.user u
		where o.deletedAt is null
		and (:status is null or o.status = :status)
		and (:keyword is null
			or lower(u.email) like lower(concat('%', :keyword, '%'))
			or lower(o.orderNumber) like lower(concat('%', :keyword, '%')))
		""")
	Page<Order> findAdminOrders(
		@Param("keyword") String keyword,
		@Param("status") OrderStatus status,
		Pageable pageable
	);
	
	/**
	 * 주문을 비관적 락으로 조회한다.
	 *
	 * @param id 주문 ID
	 * @return 주문
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select o from Order o where o.id = :id")
	Optional<Order> findByIdForUpdate(@Param("id") Long id);
}