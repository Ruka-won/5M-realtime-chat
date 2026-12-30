package com.realtimechat.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.payment.entity.Payment;

import jakarta.persistence.LockModeType;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

	Optional<Payment> findByOrderId(Long orderId);

	@Query("SELECT p FROM Payment p JOIN FETCH p.order WHERE p.paymentId = :paymentId")
	Optional<Payment> findByPaymentId(@Param("paymentId") String paymentId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Payment p WHERE p.order.id = :orderId")
	Optional<Payment> findByOrderIdForUpdate(@Param("orderId") Long orderId);
}