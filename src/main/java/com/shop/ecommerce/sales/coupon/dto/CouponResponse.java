package com.shop.ecommerce.sales.coupon.dto;

import com.shop.ecommerce.sales.coupon.entity.Coupon;
import com.shop.ecommerce.sales.coupon.entity.CouponKind;
import com.shop.ecommerce.sales.coupon.entity.CouponState;
import java.time.Instant;

public record CouponResponse(
        Integer id,
        String code,
        CouponKind kind,
        long value,
        Long minSubtotal,
        Instant startsAt,
        Instant endsAt,
        Integer maxUses,
        int maxUsesPerUser,
        boolean active,
        CouponState state
) {
    public static CouponResponse from(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getKind(),
                coupon.getValue(),
                coupon.getMinSubtotal(),
                coupon.getStartsAt(),
                coupon.getEndsAt(),
                coupon.getMaxUses(),
                coupon.getMaxUsesPerUser(),
                coupon.isActive(),
                CouponState.of(coupon, Instant.now())
        );
    }
}
