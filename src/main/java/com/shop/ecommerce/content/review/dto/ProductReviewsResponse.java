package com.shop.ecommerce.content.review.dto;

import com.shop.ecommerce.common.web.PageResponse;


// the reviews part of a product page: the average, then the list
public record ProductReviewsResponse(
        Double averageRating,
        PageResponse<ReviewResponse> reviews
) {
}
