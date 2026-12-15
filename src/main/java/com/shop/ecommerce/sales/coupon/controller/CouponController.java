package com.shop.ecommerce.sales.coupon.controller;

import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.sales.coupon.dto.CouponRequest;
import com.shop.ecommerce.sales.coupon.dto.CouponResponse;
import com.shop.ecommerce.sales.coupon.dto.CouponStats;
import com.shop.ecommerce.sales.coupon.entity.CouponState;
import com.shop.ecommerce.sales.coupon.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping
    public PageResponse<CouponResponse> findAll(@RequestParam(defaultValue = "") String search,
                                                @RequestParam(required = false) CouponState state,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(required = false) String sort) {
        return couponService.findAdmin(search, state, page, size, sort);
    }

    @GetMapping("/stats")
    public CouponStats stats() {
        return couponService.stats();
    }

    @GetMapping("/{id}")
    public CouponResponse findById(@PathVariable Integer id) {
        return couponService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CouponResponse create(@Valid @RequestBody CouponRequest request) {
        return couponService.create(request);
    }

    @PutMapping("/{id}")
    public CouponResponse update(@PathVariable Integer id, @Valid @RequestBody CouponRequest request) {
        return couponService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Integer id) {
        couponService.deactivate(id);
    }
}
