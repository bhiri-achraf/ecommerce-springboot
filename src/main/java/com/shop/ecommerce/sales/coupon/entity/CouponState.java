package com.shop.ecommerce.sales.coupon.entity;

import java.time.Instant;

// where a coupon is in its life, worked out from active + the dates
public enum CouponState {
    LIVE, SCHEDULED, EXPIRED, OFF;

    public static CouponState of(Coupon c, Instant now) {
        if (!c.isActive()) return OFF;
        if (c.getEndsAt() != null && c.getEndsAt().isBefore(now)) return EXPIRED;
        if (c.getStartsAt() != null && c.getStartsAt().isAfter(now)) return SCHEDULED;
        return LIVE;
    }
}
