package com.shop.ecommerce.auth.dto;

public record TokenResponse(String accessToken, String refreshToken) {
}