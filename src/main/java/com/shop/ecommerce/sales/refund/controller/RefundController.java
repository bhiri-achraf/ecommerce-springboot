package com.shop.ecommerce.sales.refund.controller;

import com.shop.ecommerce.sales.refund.dto.RefundRequest;
import com.shop.ecommerce.sales.refund.dto.RefundResponse;
import com.shop.ecommerce.sales.refund.service.RefundService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders/{orderId}/refunds")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @GetMapping
    public List<RefundResponse> findByOrder(@PathVariable Integer orderId) {
        return refundService.findByOrder(orderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RefundResponse create(@PathVariable Integer orderId, @Valid @RequestBody RefundRequest request) {
        return refundService.create(orderId, request);
    }
}
