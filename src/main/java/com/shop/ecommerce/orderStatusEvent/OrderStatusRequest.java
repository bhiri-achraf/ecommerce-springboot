package com.shop.ecommerce.orderStatusEvent;

import com.shop.ecommerce.order.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusRequest(
        @NotNull OrderStatus status,
        @Size(max = 255) String note
) {
}