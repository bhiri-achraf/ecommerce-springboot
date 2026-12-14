package com.shop.ecommerce.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull Integer skuId,
        @NotNull @Min(1) Integer quantity
) {
}
