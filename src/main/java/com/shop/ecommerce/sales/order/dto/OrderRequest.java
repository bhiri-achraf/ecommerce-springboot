package com.shop.ecommerce.sales.order.dto;

import com.shop.ecommerce.sales.payment.entity.PaymentProvider;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotNull Integer addressId,
        @NotNull Integer shippingMethodId,
        @NotNull PaymentProvider paymentProvider,
        @Size(max = 50) String couponCode
) {
}
