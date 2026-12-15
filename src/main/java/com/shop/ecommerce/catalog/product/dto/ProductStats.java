package com.shop.ecommerce.catalog.product.dto;

// the cards above the products table
public record ProductStats(long total, long active, long draft, long archived, long activeOutOfStock) {
}
