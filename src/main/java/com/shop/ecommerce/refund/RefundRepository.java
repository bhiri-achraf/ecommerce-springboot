package com.shop.ecommerce.refund;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Integer> {
    List<Refund> findByPaymentIdOrderByIdAsc(Integer paymentId);
}
