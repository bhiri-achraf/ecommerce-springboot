package com.shop.ecommerce.sales.refund.repository;

import com.shop.ecommerce.sales.refund.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Integer> {
    List<Refund> findByPaymentIdOrderByIdAsc(Integer paymentId);
}
