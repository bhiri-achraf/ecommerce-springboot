package com.shop.ecommerce.customer.user.dto;

import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.entity.UserRole;
import com.shop.ecommerce.customer.user.entity.UserType;
import java.time.Instant;
import java.util.EnumSet;

public record UserResponse(
        int id,
        String email,
        String username,
        String phoneNumber,
        Instant emailVerifiedAt,
        UserRole userRole,
        String companyRef,
        UserType type,
        String avatarUrl,
        boolean active
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getPhoneNumber(),
                user.getEmailVerifiedAt(),
                user.getUserRole(),
                user.getCompanyRef(),
                user.getUserType(),
                user.getAvatarUrl(),
                user.isActive()
        );
    }
}
