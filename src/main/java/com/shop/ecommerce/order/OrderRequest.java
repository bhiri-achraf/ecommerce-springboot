package com.shop.ecommerce.order;

import com.shop.ecommerce.payment.PaymentProvider;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotNull Integer addressId,
        @NotNull Integer shippingMethodId,
        @NotNull PaymentProvider paymentProvider,
        @Size(max = 50) String couponCode
) {
}
