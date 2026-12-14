package com.shop.ecommerce.review;

import java.time.Instant;

public record ReviewResponse(
        Integer id,
        Integer productId,
        String username,
        int rating,
        String title,
        String body,
        boolean verifiedPurchase,
        boolean approved,
        Instant createdAt
) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getUser().getUsername(),
                review.getRating(),
                review.getTitle(),
                review.getBody(),
                review.getOrderItem() != null,
                review.isApproved(),
                review.getCreatedAt()
        );
    }
}
