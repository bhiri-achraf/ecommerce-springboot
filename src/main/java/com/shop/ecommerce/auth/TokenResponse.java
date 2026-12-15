package com.shop.ecommerce.auth;

public record TokenResponse(String accessToken, String refreshToken) {
}