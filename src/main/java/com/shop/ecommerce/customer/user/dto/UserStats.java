package com.shop.ecommerce.customer.user.dto;

// the cards above the users table
public record UserStats(long total, long customers, long admins, long notVerified, long inactive) {
}
