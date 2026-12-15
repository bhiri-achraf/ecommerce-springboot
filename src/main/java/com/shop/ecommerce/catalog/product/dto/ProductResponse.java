package com.shop.ecommerce.catalog.product.dto;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.tag.dto.TagResponse;
import com.shop.ecommerce.catalog.unit.entity.Unit;
import java.util.Comparator;
import java.util.List;

public record ProductResponse(
        Integer id, Integer categoryId, String label, String slug, String summary, String description,
        String brand, ProductStatus status, Integer unitId, Integer saleUnitId, int minOrderQty, List<TagResponse> tags
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getCategory().getId(), p.getLabel(), p.getSlug(), p.getSummary(), p.getDescription(),
                p.getBrand(), p.getStatus(), idOf(p.getUnit()), idOf(p.getSaleUnit()), p.getMinOrderQty(),
                p.getTags().stream().map(TagResponse::from).sorted(Comparator.comparing(TagResponse::label)).toList()
        );
    }

    // a unit is optional, so it can be null
    private static Integer idOf(Unit unit) {
        return unit == null ? null : unit.getId();
    }
}