package com.shop.ecommerce.sales.payment.repository;

import com.shop.ecommerce.sales.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    // the latest payment of this order
    Optional<Payment> findFirstByOrderIdOrderByIdDesc(Integer orderId);
}
