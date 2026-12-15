package com.shop.ecommerce.content.review.dto;

import com.shop.ecommerce.content.review.entity.Review;
import java.time.Instant;

public record ReviewResponse(
        Integer id,
        Integer productId,
        String productLabel,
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
                review.getProduct().getLabel(),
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
