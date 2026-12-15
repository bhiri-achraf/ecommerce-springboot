package com.shop.ecommerce.sales.order.dto;

import com.shop.ecommerce.sales.order.entity.Order;
import com.shop.ecommerce.sales.order.entity.OrderItem;
import com.shop.ecommerce.sales.order.entity.OrderStatus;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Integer id,
        String reference,
        OrderStatus status,
        String couponCode,
        Instant createdAt,
        long subtotalHt,
        long tvaTotal,
        long discountTotal,
        long shippingPrice,
        long grandTotal,
        String shipFullName,
        String shipPhone,
        String shipLine1,
        String shipCity,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order, List<OrderItem> items) {
        return new OrderResponse(
                order.getId(),
                order.getReference(),
                order.getStatus(),
                order.getCouponCode(),
                order.getCreatedAt(),
                order.getSubtotalHt(),
                order.getTvaTotal(),
                order.getDiscountTotal(),
                order.getShippingPrice(),
                order.getGrandTotal(),
                order.getShipFullName(),
                order.getShipPhone(),
                order.getShipLine1(),
                order.getShipCity(),
                items.stream().map(OrderItemResponse::from).toList()
        );
    }
}