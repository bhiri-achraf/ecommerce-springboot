package com.shop.ecommerce.sales.coupon.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "coupon")
@Getter
@Setter
@NoArgsConstructor
public class Coupon extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponKind kind;

    // FIXED_AMOUNT: millimes (10000 = 10 TND). PERCENT: hundredths of a percent (1050 = 10.5%)
    @Column(nullable = false)
    private long value;

    // in millimes: the items must cost at least this much
    private Long minSubtotal;

    private Instant startsAt;

    private Instant endsAt;

    private Integer maxUses;

    @Column(nullable = false)
    private int maxUsesPerUser = 1;

    @Column(nullable = false)
    private boolean active = true;


}
