package com.shop.ecommerce.sales.coupon.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "coupon")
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public CouponKind getKind() {
        return kind;
    }

    public void setKind(CouponKind kind) {
        this.kind = kind;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }

    public Long getMinSubtotal() {
        return minSubtotal;
    }

    public void setMinSubtotal(Long minSubtotal) {
        this.minSubtotal = minSubtotal;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(Instant endsAt) {
        this.endsAt = endsAt;
    }

    public Integer getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(Integer maxUses) {
        this.maxUses = maxUses;
    }

    public int getMaxUsesPerUser() {
        return maxUsesPerUser;
    }

    public void setMaxUsesPerUser(int maxUsesPerUser) {
        this.maxUsesPerUser = maxUsesPerUser;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
