package com.shop.ecommerce.sales.payment.dto;

import jakarta.validation.constraints.Size;

public record PaymentPaidRequest(
        @Size(max = 255) String providerRef
) {
}
