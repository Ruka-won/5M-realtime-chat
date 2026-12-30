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

public interface OrderRepository extends JpaRepository<Order, Long> {

	Page<Order> findAllByUserIdAndDeletedAtIsNull(Long userId, Pageable pageable);

	Optional<Order> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);

	Optional<Order> findByIdAndDeletedAtIsNull(Long id);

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
}
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select o from Order o where o.id = :id")
	Optional<Order> findByIdForUpdate(@Param("id") Long id);
}
