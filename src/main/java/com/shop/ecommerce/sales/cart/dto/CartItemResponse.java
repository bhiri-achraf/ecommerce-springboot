package com.shop.ecommerce.sales.cart.dto;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.sales.cart.entity.CartItem;


public record CartItemResponse(
        Integer id,
        Integer cartId,
        Integer skuId,
        String label,
        String code,
        String productSlug,
        String options,
        String imageUrl,
        int quantity,
        long priceTtc,
        long totalTtc
) {
    // imageUrl: the first picture of the product, or null
    public static CartItemResponse from(CartItem item, String imageUrl) {
        Sku sku = item.getSku();
        long price = SkuResponse.priceTtc(sku);
        return new CartItemResponse(
                item.getId(),
                item.getCart().getId(),
                sku.getId(),
                sku.getProduct().getLabel(),
                sku.getCode(),
                sku.getProduct().getSlug(),
                // "Blue / M": the variant, sorted by attribute so it reads the same every time
                sku.getValues().stream()
                        .sorted(java.util.Comparator.comparing((AttributeValue v) -> v.getAttribute().getName()))
                        .map(AttributeValue::getLabel)
                        .collect(java.util.stream.Collectors.joining(" / ")),
                imageUrl,
                item.getQuantity(),
                price,
                price * item.getQuantity()
        );
    }
}
