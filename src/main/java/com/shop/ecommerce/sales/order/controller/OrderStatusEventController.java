package com.shop.ecommerce.sales.order.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.sales.order.dto.OrderStatusEventResponse;
import com.shop.ecommerce.sales.order.dto.OrderStatusRequest;
import com.shop.ecommerce.sales.order.service.OrderStatusEventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderStatusEventController {

    private final OrderStatusEventService orderStatusEventService;

    public OrderStatusEventController(OrderStatusEventService orderStatusEventService) {
        this.orderStatusEventService = orderStatusEventService;
    }

    // customer: follow my order
    @GetMapping("/me/orders/{orderId}/status")
    public List<OrderStatusEventResponse> findMine(@CurrentUserId Integer userId, @PathVariable Integer orderId) {
        return orderStatusEventService.findByUserAndOrder(userId, orderId);
    }

    // admin: the history of an order
    @GetMapping("/admin/orders/{orderId}/status")
    public List<OrderStatusEventResponse> findByOrderId(@PathVariable Integer orderId) {
        return orderStatusEventService.findByOrderId(orderId);
    }

    // admin: change the status
    @PostMapping("/admin/orders/{orderId}/status")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderStatusEventResponse changeStatus(@PathVariable Integer orderId,
                                                 @Valid @RequestBody OrderStatusRequest request) {
        return orderStatusEventService.changeStatus(orderId, request);
    }
}
