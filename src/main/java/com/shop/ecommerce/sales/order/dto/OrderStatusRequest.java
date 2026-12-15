package com.shop.ecommerce.sales.order.dto;

import com.shop.ecommerce.sales.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusRequest(
        @NotNull OrderStatus status,
        @Size(max = 255) String note
) {
}