package com.shop.ecommerce.catalog.product.dto;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.product.entity.StockLevel;
import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.tag.dto.TagResponse;
import java.util.Comparator;
import java.util.List;

// one row of the admin products table: the product + what its SKUs and images say
public record ProductListItem(
        Integer id, String label, String slug, String brand, ProductStatus status,
        Integer categoryId, String categoryLabel, String coverUrl,
        int skuCount, String skuCode, int stock, StockLevel stockLevel,
        Long minPriceTtc, Long maxPriceTtc, List<TagResponse> tags
) {
    // skus: the active SKUs of this product; coverUrl: its first image, or null
    public static ProductListItem from(Product p, List<Sku> skus, String coverUrl) {
        int stock = skus.stream().mapToInt(Sku::getStockQuantity).sum();
        List<Long> prices = skus.stream().map(SkuResponse::priceTtc).sorted().toList();
        return new ProductListItem(
                p.getId(), p.getLabel(), p.getSlug(), p.getBrand(), p.getStatus(),
                p.getCategory().getId(), p.getCategory().getLabel(), coverUrl,
                skus.size(), skus.isEmpty() ? null : skus.getFirst().getCode(), stock, StockLevel.of(stock),
                prices.isEmpty() ? null : prices.getFirst(), prices.isEmpty() ? null : prices.getLast(),
                p.getTags().stream().map(TagResponse::from).sorted(Comparator.comparing(TagResponse::label)).toList()
        );
    }
}
