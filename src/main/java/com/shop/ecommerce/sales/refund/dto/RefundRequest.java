package com.shop.ecommerce.sales.refund.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RefundRequest(
        @NotNull @Positive Long amount,
        @Size(max = 255) String reason,
        @Size(max = 255) String providerRef
) {
}
