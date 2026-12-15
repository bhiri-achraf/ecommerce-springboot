package com.shop.ecommerce.user;

// the cards above the users table
public record UserStats(long total, long customers, long admins, long notVerified, long inactive) {
}
