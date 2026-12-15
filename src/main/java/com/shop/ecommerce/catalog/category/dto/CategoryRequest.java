package com.shop.ecommerce.catalog.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        Integer parentId,
        @NotBlank @Size(max = 255) String label,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "must look like mens-shoes")
        String slug,
        @PositiveOrZero Integer position,
        Boolean visible
) {

}
