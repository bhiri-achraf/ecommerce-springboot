package com.shop.ecommerce.review;

import com.shop.ecommerce.common.PageResponse;

// the reviews part of a product page: the average, then the list
public record ProductReviewsResponse(
        Double averageRating,
        PageResponse<ReviewResponse> reviews
) {
}
