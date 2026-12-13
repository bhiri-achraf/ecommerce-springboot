package com.shop.ecommerce.category;

import java.util.List;

public record CategoryTreeResponse(
        Integer id, String label, String slug, List<CategoryTreeResponse> children
) {
}
