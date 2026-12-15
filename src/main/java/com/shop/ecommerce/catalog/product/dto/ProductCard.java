package com.shop.ecommerce.catalog.product.dto;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.entity.SkuAvailability;

import java.util.Comparator;
import java.util.List;

// one product in the shop grid: what a card needs, nothing more
public record ProductCard(
        Integer id, String label, String slug, String brand,
        Integer categoryId, String categoryLabel, String coverUrl,
        Long minPriceTtc, Long maxPriceTtc, Integer discountRate,
        Integer defaultSkuId, int skuCount, boolean inStock
) {
    // skus: the active SKUs of this product; coverUrl: its first image, or null
    public static ProductCard from(Product p, List<Sku> skus, String coverUrl) {
        List<Sku> sellable = skus.stream().filter(ProductCard::canOrder).toList();
        // the button "add to cart" uses the cheapest SKU that can be ordered
        Sku cheapest = (sellable.isEmpty() ? skus : sellable).stream()
                .min(Comparator.comparingLong(SkuResponse::priceTtc)).orElse(null);
        List<Long> prices = skus.stream().map(SkuResponse::priceTtc).sorted().toList();
        Integer discount = cheapest == null || cheapest.getDiscountRate() == null
                || cheapest.getDiscountRate().signum() == 0 ? null : cheapest.getDiscountRate().intValue();
        return new ProductCard(
                p.getId(), p.getLabel(), p.getSlug(), p.getBrand(),
                p.getCategory().getId(), p.getCategory().getLabel(), coverUrl,
                prices.isEmpty() ? null : prices.getFirst(), prices.isEmpty() ? null : prices.getLast(), discount,
                cheapest == null ? null : cheapest.getId(), skus.size(), !sellable.isEmpty()
        );
    }

    private static boolean canOrder(Sku s) {
        return s.isAllowOrder() && s.getAvailability() != SkuAvailability.OUT_OF_STOCK && s.getStockQuantity() > 0;
    }
}
