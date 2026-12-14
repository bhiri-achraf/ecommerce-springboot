package com.shop.ecommerce.cart;


public record CartResponse(
        int id, int userId, String sessionToken
        ) {

    public static CartResponse from(Cart cart) {
        return new CartResponse(cart.getId(), cart.getUser().getId(), cart.getSessionToken());
    }
}
