package com.shop.ecommerce.coupon;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, Integer> {
    long countByCouponId(Integer couponId);
    long countByCouponIdAndUserId(Integer couponId, Integer userId);
    void deleteByOrderId(Integer orderId);
}
