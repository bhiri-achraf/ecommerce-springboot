package com.shop.ecommerce.catalog.sku.dto;

import com.shop.ecommerce.catalog.sku.entity.SkuAvailability;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record SkuRequest(
        @NotBlank @Size(max = 255) String code,
        @Size(max = 255) String barcode,
        @NotNull @PositiveOrZero Long priceHt,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal tvaRate,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal discountRate,
        SkuAvailability availability,
        Boolean allowOrder,
        Boolean active,
        Set<@NotNull Integer> valueIds
) {
}
