package com.shop.ecommerce.sales.order.repository;

import com.shop.ecommerce.sales.order.entity.OrderStatusEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusEventRepository extends JpaRepository<OrderStatusEvent, Integer> {
    List<OrderStatusEvent> findByOrderIdOrderByIdAsc(Integer orderId);
}