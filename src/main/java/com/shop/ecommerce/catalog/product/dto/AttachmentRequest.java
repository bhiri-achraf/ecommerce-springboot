package com.shop.ecommerce.catalog.product.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AttachmentRequest(
        @NotBlank @Size(max = 255) String label,
        @Size(max = 2000) @Pattern(regexp = "^https?://\\S+$", message = "must start with http:// or https://") String url,
        @Size(max = 2000) @Pattern(regexp = "^https?://\\S+$", message = "must start with http:// or https://") String externalLink,
        @PositiveOrZero Integer position
) {
    @AssertTrue(message = "send a url or an externalLink")
    public boolean isLinkPresent() {
        return url != null || externalLink != null;
    }
}