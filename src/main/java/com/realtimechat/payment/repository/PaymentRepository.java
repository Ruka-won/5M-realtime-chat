package com.realtimechat.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.realtimechat.payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

	Optional<Payment> findByOrderId(Long orderId);

	@Query("SELECT p FROM Payment p JOIN FETCH p.order WHERE p.paymentId = :paymentId")
	Optional<Payment> findByPaymentId(@Param("paymentId") String paymentId);
}