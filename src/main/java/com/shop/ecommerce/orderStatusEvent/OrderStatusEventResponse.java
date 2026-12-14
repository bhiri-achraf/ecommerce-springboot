package com.shop.ecommerce.orderStatusEvent;

import com.shop.ecommerce.order.OrderStatus;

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