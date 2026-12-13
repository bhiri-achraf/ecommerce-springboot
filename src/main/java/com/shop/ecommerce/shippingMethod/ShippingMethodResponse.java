package com.shop.ecommerce.shippingMethod;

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
