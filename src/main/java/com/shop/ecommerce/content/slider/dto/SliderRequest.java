package com.shop.ecommerce.content.slider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SliderRequest(
        @Size(max = 255) String title,
        @Size(max = 255) String description,
        @NotBlank @Size(max = 2000) String imageUrl,
        @Size(max = 2000) String linkUrl,
        @PositiveOrZero Integer position,
        Boolean visible
) {
}
