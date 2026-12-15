package com.shop.ecommerce.sales.coupon.service;

import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.common.web.Paging;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.sales.coupon.dto.CouponRequest;
import com.shop.ecommerce.sales.coupon.dto.CouponResponse;
import com.shop.ecommerce.sales.coupon.dto.CouponStats;
import com.shop.ecommerce.sales.coupon.entity.Coupon;
import com.shop.ecommerce.sales.coupon.entity.CouponKind;
import com.shop.ecommerce.sales.coupon.entity.CouponRedemption;
import com.shop.ecommerce.sales.coupon.entity.CouponState;
import com.shop.ecommerce.sales.coupon.repository.CouponRedemptionRepository;
import com.shop.ecommerce.sales.coupon.repository.CouponRepository;
import com.shop.ecommerce.sales.order.entity.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;

    public CouponService(CouponRepository couponRepository,
                         CouponRedemptionRepository couponRedemptionRepository) {
        this.couponRepository = couponRepository;
        this.couponRedemptionRepository = couponRedemptionRepository;
    }

    // ---- admin ----

    private static final Map<String, String> ADMIN_SORTS = Map.of(
            "code", "code", "createdAt", "createdAt", "startsAt", "startsAt", "endsAt", "endsAt");

    public PageResponse<CouponResponse> findAdmin(String search, CouponState state, int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, ADMIN_SORTS, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(couponRepository.adminSearch(search.trim(), state == null ? null : state.name(),
                Instant.now(), pageable).map(CouponResponse::from));
    }

    public CouponStats stats() {
        Instant now = Instant.now();
        return new CouponStats(
                couponRepository.count(),
                countIn(CouponState.LIVE, now),
                countIn(CouponState.SCHEDULED, now),
                countIn(CouponState.EXPIRED, now) + countIn(CouponState.OFF, now));
    }

    private long countIn(CouponState state, Instant now) {
        return couponRepository.adminSearch("", state.name(), now, Pageable.ofSize(1)).getTotalElements();
    }

    public List<CouponResponse> findAll() {
        return couponRepository.findAllByOrderByIdDesc()
                .stream().map(CouponResponse::from).toList();
    }

    public CouponResponse findById(Integer id) {
        return CouponResponse.from(getOrThrow(id));
    }

    @Transactional
    public CouponResponse create(CouponRequest request) {
        if (couponRepository.existsByCode(normalize(request.code()))) {
            throw new ConflictException("Code already used: " + request.code());
        }
        Coupon coupon = new Coupon();
        apply(coupon, request);
        return CouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public CouponResponse update(Integer id, CouponRequest request) {
        Coupon coupon = getOrThrow(id);
        if (couponRepository.existsByCodeAndIdNot(normalize(request.code()), id)) {
            throw new ConflictException("Code already used: " + request.code());
        }
        apply(coupon, request);
        return CouponResponse.from(coupon);
    }

    // old orders used it, so we turn it off instead of deleting it
    @Transactional
    public void deactivate(Integer id) {
        getOrThrow(id).setActive(false);
    }

    // ---- used by Buy and Cancel ----

    // finds the coupon and checks every rule
    @Transactional
    public Coupon getUsable(String code, Integer userId, long itemsTtc) {
        Coupon coupon = couponRepository.findAndLockByCode(normalize(code))
                .filter(Coupon::isActive)
                .orElseThrow(() -> new NotFoundException("Coupon not found: " + code));

        Instant now = Instant.now();
        if (coupon.getStartsAt() != null && now.isBefore(coupon.getStartsAt())) {
            throw new ConflictException("This coupon is not valid yet");
        }
        if (coupon.getEndsAt() != null && !now.isBefore(coupon.getEndsAt())) {
            throw new ConflictException("This coupon has expired");
        }
        if (coupon.getMinSubtotal() != null && itemsTtc < coupon.getMinSubtotal()) {
            throw new ConflictException("This coupon needs at least " + coupon.getMinSubtotal() + " millimes of items");
        }
        if (coupon.getMaxUses() != null
                && couponRedemptionRepository.countByCouponId(coupon.getId()) >= coupon.getMaxUses()) {
            throw new ConflictException("This coupon is no longer available");
        }
        if (couponRedemptionRepository.countByCouponIdAndUserId(coupon.getId(), userId) >= coupon.getMaxUsesPerUser()) {
            throw new ConflictException("You have already used this coupon");
        }
        return coupon;
    }

    // how much the customer saves, in millimes: never more than the price of the items
    public long discount(Coupon coupon, long itemsTtc) {
        if (coupon.getKind() == CouponKind.FIXED_AMOUNT) {
            return Math.min(coupon.getValue(), itemsTtc);
        }
        return BigDecimal.valueOf(itemsTtc)
                .multiply(BigDecimal.valueOf(coupon.getValue()))
                .divide(BigDecimal.valueOf(10_000), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    @Transactional
    public void redeem(Coupon coupon, Order order, User user) {
        CouponRedemption redemption = new CouponRedemption();
        redemption.setCoupon(coupon);
        redemption.setOrder(order);
        redemption.setUser(user);
        couponRedemptionRepository.save(redemption);
    }

    // the order is cancelled: the customer can use the coupon again
    @Transactional
    public void release(Order order) {
        couponRedemptionRepository.deleteByOrderId(order.getId());
    }

    // ---- helpers ----

    private void apply(Coupon coupon, CouponRequest request) {
        coupon.setCode(normalize(request.code()));
        coupon.setKind(request.kind());
        coupon.setValue(request.value());
        coupon.setMinSubtotal(request.minSubtotal());
        coupon.setStartsAt(request.startsAt());
        coupon.setEndsAt(request.endsAt());
        coupon.setMaxUses(request.maxUses());
        coupon.setMaxUsesPerUser(request.maxUsesPerUser() == null ? 1 : request.maxUsesPerUser());
        // not sent: keep the current value
        if (request.active() != null) coupon.setActive(request.active());
    }

    // "welcome10" and "WELCOME10" are the same coupon
    private String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private Coupon getOrThrow(Integer id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Coupon not found: " + id));
    }
}
