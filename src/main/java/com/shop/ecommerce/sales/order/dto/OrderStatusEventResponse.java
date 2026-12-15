package com.shop.ecommerce.sales.order.dto;

import com.shop.ecommerce.sales.order.entity.OrderStatus;
import com.shop.ecommerce.sales.order.entity.OrderStatusEvent;
import java.time.Instant;

public record OrderStatusEventResponse(
        Integer id,
        Integer orderId,
        OrderStatus status,
        String note,
        Instant createdAt
) {
    public static OrderStatusEventResponse from(OrderStatusEvent event) {
        return new OrderStatusEventResponse(
                event.getId(),
                event.getOrder().getId(),
                event.getStatus(),
                event.getNote(),
                event.getCreatedAt()
        );
    }
}