package com.shop.ecommerce.content.review.dto;

// the cards above the reviews table; averageRating is null when nothing is approved yet
public record ReviewStats(long pending, long approved, Double averageRating, long verified) {
}
