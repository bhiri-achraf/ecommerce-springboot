package com.shop.ecommerce.catalog.category.dto;

import com.shop.ecommerce.catalog.category.entity.Category;

public record CategoryResponse(
        Integer id, Integer parentId, String label, String slug, int position, boolean visible
) {
    public  static CategoryResponse from(Category c){
        Integer parentId = c.getParent() == null ? null : c.getParent().getId();
        return new CategoryResponse(c.getId(), parentId, c.getLabel(), c.getSlug(), c.getPosition(), c.isVisible());
    }
}
