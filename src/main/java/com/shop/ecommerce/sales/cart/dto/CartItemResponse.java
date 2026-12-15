package com.shop.ecommerce.sales.cart.dto;

import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.sales.cart.entity.CartItem;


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
