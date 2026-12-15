package com.shop.ecommerce.catalog.unit.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UnitRequest(
        @NotBlank @Size(max = 255) String label,
        @NotBlank @Size(max = 255) String code,
        @Min(1) Integer minimalQuantity
) {
}
