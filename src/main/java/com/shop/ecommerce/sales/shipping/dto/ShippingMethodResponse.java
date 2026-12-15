package com.shop.ecommerce.sales.shipping.dto;

import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;

public record ShippingMethodResponse(
        int id ,String label,long price, Long freeAbove,boolean active
) {
    public static ShippingMethodResponse from(ShippingMethod shippingMethod) {
        return new ShippingMethodResponse(
                shippingMethod.getId(),
                shippingMethod.getLabel(),
                shippingMethod.getPrice(),
                shippingMethod.getFreeAbove(),
                shippingMethod.isActive()
        );
    }
}
