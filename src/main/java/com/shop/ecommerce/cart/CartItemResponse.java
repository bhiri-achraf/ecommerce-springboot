package com.shop.ecommerce.cart;

public record CartItemResponse(
        Integer id,
        Integer cartId,
        Integer skuId,
        int quantity
) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getCart().getId(),
                item.getSku().getId(),
                item.getQuantity()
        );
    }
}