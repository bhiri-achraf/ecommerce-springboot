package com.shop.ecommerce.catalog.category.dto;

import java.util.List;

public record CategoryTreeResponse(
        Integer id, String label, String slug, List<CategoryTreeResponse> children
) {
}
