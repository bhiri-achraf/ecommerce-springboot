package com.shop.ecommerce.catalog.attribute.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AttributeValueRequest(

        @NotBlank @Size(max = 255) String label,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "must look like #FF0000") String colorCode,
        @PositiveOrZero Integer position
) {
}
