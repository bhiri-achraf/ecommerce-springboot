package com.shop.ecommerce.content.media.dto;

import com.shop.ecommerce.content.media.entity.MediaKind;
import jakarta.validation.constraints.*;

import java.util.Objects;
import java.util.stream.Stream;

public record MediaRequest(
        MediaKind kind,
        @NotBlank @Size(max = 2000) @Pattern(regexp = "^https?://\\S+$", message = "must start with http:// or https://") String url,
        @Size(max = 255) String alt,
        @PositiveOrZero Integer position,
        Integer productId,
        Integer attributeValueId,
        Integer categoryId
) {
    @AssertTrue(message = "send exactly one of productId, attributeValueId, categoryId")
    public boolean isOneOwner() {
        return Stream.of(productId, attributeValueId, categoryId).filter(Objects::nonNull).count() == 1;
    }
}
