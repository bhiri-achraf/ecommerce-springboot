package com.shop.ecommerce.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UserRequest(

        @NotBlank @Size(max = 255) @Email String email,
        @NotBlank @Size(max = 255) String username,
        @Size(max = 255) String phoneNumber,
        UserType userType,
        @Size(max = 255) String companyRef,
        UserRole userRole,
        @Size(max = 2000) String avatarUrl,
        Boolean active
) {
}
