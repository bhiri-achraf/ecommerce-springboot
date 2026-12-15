package com.shop.ecommerce.sales.coupon.dto;

import com.shop.ecommerce.sales.coupon.entity.CouponKind;
import jakarta.validation.constraints.*;

import java.time.Instant;

public record CouponRequest(
        @NotBlank @Size(max = 50) @Pattern(regexp = "[A-Za-z0-9_-]+", message = "letters, numbers, - and _ only") String code,
        @NotNull CouponKind kind,
        @NotNull @Positive Long value,
        @PositiveOrZero Long minSubtotal,
        Instant startsAt,
        Instant endsAt,
        @Positive Integer maxUses,
        @Positive Integer maxUsesPerUser,
        Boolean active
) {
    @AssertTrue(message = "a percentage can't be above 10000 (= 100%)")
    public boolean isPercentValid() {
        return kind != CouponKind.PERCENT || value == null || value <= 10_000;
    }

    @AssertTrue(message = "endsAt must be after startsAt")
    public boolean isPeriodValid() {
        return startsAt == null || endsAt == null || endsAt.isAfter(startsAt);
    }
}
