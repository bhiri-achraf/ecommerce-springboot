package com.shop.ecommerce.catalog.product.dto;

import java.util.List;

// what the filter panel can offer for the current category and search
public record ShopFacets(List<BrandCount> brands, Long minPrice, Long maxPrice) {

    public record BrandCount(String brand, long count) {
    }
}
