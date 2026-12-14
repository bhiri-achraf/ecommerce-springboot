package com.shop.ecommerce.payment;

import jakarta.validation.constraints.Size;

public record PaymentPaidRequest(
        @Size(max = 255) String providerRef
) {
}
