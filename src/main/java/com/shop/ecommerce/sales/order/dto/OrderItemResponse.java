package com.shop.ecommerce.sales.order.dto;

import com.shop.ecommerce.sales.order.entity.OrderItem;

public record OrderItemResponse(
        Integer id,
        String label,
        String skuCode,
        int quantity,
        long lineTotalTtc
) {
    public static OrderItemResponse from(OrderItem orderItem) {
        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getLabel(),
                orderItem.getSkuCode(),
                orderItem.getQuantity(),
                orderItem.getLineTotalTtc()
        );
    }
}
