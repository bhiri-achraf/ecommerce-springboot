package com.shop.ecommerce.order;

import jakarta.validation.constraints.NotNull;

public record OrderRequest(
        @NotNull Integer addressId,
        @NotNull Integer shippingMethodId
) {
}
