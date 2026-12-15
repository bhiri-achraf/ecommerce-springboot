package com.shop.ecommerce.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank @Size(max = 255) @Email String email,
        @NotBlank @Size(max = 255) String username,
        @Size(max = 255) String phoneNumber,
        @NotBlank @Size(min = 8, message = "must have at least 8 characters") String password
) {
    @AssertTrue(message = "password is too long")
    public boolean isPasswordShortEnough() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
