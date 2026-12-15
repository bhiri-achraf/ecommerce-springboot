package com.shop.ecommerce.catalog.product.dto;

import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import jakarta.validation.constraints.*;

import java.util.Set;

public record ProductRequest(

        @NotNull Integer categoryId,
        @NotBlank @Size(max=255) String label,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "must look like running-shoes")
        String slug,
        @Size(max = 255) String summary,
        String description,
        @Size(max = 255) String brand,
        ProductStatus status,
        Integer unitId,
        Integer saleUnitId,
        @Min(1) Integer minOrderQty,
        Set<@NotNull Integer> tagIds
) {
}
