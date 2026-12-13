package com.shop.ecommerce.product;

import com.shop.ecommerce.unit.Unit;

public record ProductResponse(
        Integer id, Integer categoryId, String label, String slug, String summary, String description,
        String brand, ProductStatus status, Integer unitId, Integer saleUnitId, int minOrderQty
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getCategory().getId(), p.getLabel(), p.getSlug(), p.getSummary(), p.getDescription(),
                p.getBrand(), p.getStatus(), idOf(p.getUnit()), idOf(p.getSaleUnit()), p.getMinOrderQty()
        );
    }

    // a unit is optional, so it can be null
    private static Integer idOf(Unit unit) {
        return unit == null ? null : unit.getId();
    }
}