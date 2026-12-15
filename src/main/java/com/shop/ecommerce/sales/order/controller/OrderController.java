package com.shop.ecommerce.sales.order.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.sales.order.dto.OrderRequest;
import com.shop.ecommerce.sales.order.dto.OrderResponse;
import com.shop.ecommerce.sales.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> findAll(@CurrentUserId Integer userId) {
        return orderService.findAll(userId);
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@CurrentUserId  Integer userId, @PathVariable Integer id) {
        return orderService.findById(userId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse buy(@CurrentUserId  Integer userId, @Valid @RequestBody OrderRequest request) {
        return orderService.buy(userId, request);
    }
}