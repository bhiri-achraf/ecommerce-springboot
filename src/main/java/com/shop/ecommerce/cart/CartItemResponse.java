package com.shop.ecommerce.cart;

import com.shop.ecommerce.sku.Sku;
import com.shop.ecommerce.sku.SkuResponse;

public record CartItemResponse(
        Integer id,
        Integer cartId,
        Integer skuId,
        String label,
        String code,
        int quantity,
        long priceTtc,
        long totalTtc
) {
    public static CartItemResponse from(CartItem item) {
        Sku sku = item.getSku();
        long price = SkuResponse.priceTtc(sku);
        return new CartItemResponse(
                item.getId(),
                item.getCart().getId(),
                sku.getId(),
                sku.getProduct().getLabel(),
                sku.getCode(),
                item.getQuantity(),
                price,
                price * item.getQuantity()
        );
    }
}
