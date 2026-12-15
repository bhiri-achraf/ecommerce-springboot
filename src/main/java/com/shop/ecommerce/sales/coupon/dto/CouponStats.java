package com.shop.ecommerce.sales.coupon.dto;

// the cards above the coupons table
public record CouponStats(long total, long live, long scheduled, long ended) {
}
