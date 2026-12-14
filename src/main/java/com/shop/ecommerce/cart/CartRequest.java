package com.shop.ecommerce.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartRequest(
        @NotNull Integer skuId,
        @NotNull @Min(1) Integer quantity
) {
}
