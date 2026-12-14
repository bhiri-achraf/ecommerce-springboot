package com.shop.ecommerce.coupon;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Integer> {
    List<Coupon> findAllByOrderByIdDesc();
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);

    // locked, so two customers can't both take the last use
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Coupon c where c.code = :code")
    Optional<Coupon> findAndLockByCode(String code);
}
