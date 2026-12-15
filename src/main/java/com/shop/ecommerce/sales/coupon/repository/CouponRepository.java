package com.shop.ecommerce.sales.coupon.repository;

import com.shop.ecommerce.sales.coupon.entity.Coupon;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Integer> {
    List<Coupon> findAllByOrderByIdDesc();

    // admin table; state is a CouponState name (LIVE, SCHEDULED, EXPIRED, OFF) or null for all
    @Query("""
            SELECT c FROM Coupon c
            WHERE LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%'))
              AND (:state IS NULL
                   OR (:state = 'OFF' AND c.active = false)
                   OR (:state = 'EXPIRED' AND c.active = true AND c.endsAt < :now)
                   OR (:state = 'SCHEDULED' AND c.active = true AND c.startsAt > :now
                       AND (c.endsAt IS NULL OR c.endsAt >= :now))
                   OR (:state = 'LIVE' AND c.active = true
                       AND (c.startsAt IS NULL OR c.startsAt <= :now)
                       AND (c.endsAt IS NULL OR c.endsAt >= :now)))
            """)
    Page<Coupon> adminSearch(String search, String state, Instant now, Pageable pageable);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);

    // locked, so two customers can't both take the last use
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Coupon c where c.code = :code")
    Optional<Coupon> findAndLockByCode(String code);
}
