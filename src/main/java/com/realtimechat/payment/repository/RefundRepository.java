package com.realtimechat.payment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realtimechat.payment.entity.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {
	boolean existsByOrder_Id(Long orderId);
	Optional<Refund> findByOrder_Id(Long orderId);
	List<Refund> findAllByOrder_Id(Long orderId);
	long countByOrder_Id(Long orderId);
	void deleteAllByOrder_Id(Long orderId);
}