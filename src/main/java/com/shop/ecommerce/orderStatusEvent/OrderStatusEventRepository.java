package com.shop.ecommerce.orderStatusEvent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusEventRepository extends JpaRepository<OrderStatusEvent, Integer> {
    List<OrderStatusEvent> findByOrderIdOrderByIdAsc(Integer orderId);
}