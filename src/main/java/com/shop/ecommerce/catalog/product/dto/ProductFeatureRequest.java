package com.shop.ecommerce.catalog.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductFeatureRequest(

        @NotBlank @Size(max = 255) String title,
         @Size(max = 255) String description,
        @PositiveOrZero Integer position
        ) {
}
