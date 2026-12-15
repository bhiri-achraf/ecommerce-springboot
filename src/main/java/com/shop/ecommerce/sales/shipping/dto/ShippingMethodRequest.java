package com.shop.ecommerce.sales.shipping.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ShippingMethodRequest(
       @NotBlank @Size(max = 255) String label,
       @NotNull @PositiveOrZero Long price,
       @PositiveOrZero Long freeAbove,
        Boolean active
) {
}
