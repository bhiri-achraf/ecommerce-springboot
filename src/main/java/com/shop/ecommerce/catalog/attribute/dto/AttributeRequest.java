package com.shop.ecommerce.catalog.attribute.dto;

import com.shop.ecommerce.catalog.attribute.entity.AttributeKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AttributeRequest(
        @NotBlank @Size(max = 255) String name,
        AttributeKind kind,
        @PositiveOrZero Integer position,
        Boolean visible
) {
}
