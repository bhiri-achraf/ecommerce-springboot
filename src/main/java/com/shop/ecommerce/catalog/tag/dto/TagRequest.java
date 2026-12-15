package com.shop.ecommerce.catalog.tag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TagRequest(
        @NotBlank @Size(max = 255) String label,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "must look like summer-sale")
        String slug
) {
}
