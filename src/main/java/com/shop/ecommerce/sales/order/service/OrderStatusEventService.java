package com.shop.ecommerce.sales.order.service;

import com.shop.ecommerce.catalog.stock.service.StockMovementService;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.sales.coupon.service.CouponService;
import com.shop.ecommerce.sales.order.dto.OrderStatusEventResponse;
import com.shop.ecommerce.sales.order.dto.OrderStatusRequest;
import com.shop.ecommerce.sales.order.entity.Order;
import com.shop.ecommerce.sales.order.entity.OrderItem;
import com.shop.ecommerce.sales.order.entity.OrderStatus;
import com.shop.ecommerce.sales.order.entity.OrderStatusEvent;
import com.shop.ecommerce.sales.order.repository.OrderItemRepository;
import com.shop.ecommerce.sales.order.repository.OrderRepository;
import com.shop.ecommerce.sales.order.repository.OrderStatusEventRepository;
import com.shop.ecommerce.sales.payment.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderStatusEventService {

    private final OrderStatusEventRepository orderStatusEventRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final StockMovementService stockMovementService;
    private final CouponService couponService;
    private final PaymentService paymentService;

    public OrderStatusEventService(OrderStatusEventRepository orderStatusEventRepository,
                                   OrderRepository orderRepository,
                                   OrderItemRepository orderItemRepository,
                                   StockMovementService stockMovementService,
                                   CouponService couponService,
                                   PaymentService paymentService) {
        this.orderStatusEventRepository = orderStatusEventRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.stockMovementService = stockMovementService;
        this.couponService = couponService;
        this.paymentService = paymentService;
    }

    // admin: the history of any order
    public List<OrderStatusEventResponse> findByOrderId(Integer orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found: " + orderId);
        }
        return history(orderId);
    }

    // customer: the history of one of their own orders
    public List<OrderStatusEventResponse> findByUserAndOrder(Integer userId, Integer orderId) {
        orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        return history(orderId);
    }

    // admin button: change the status
    @Transactional
    public OrderStatusEventResponse changeStatus(Integer orderId, OrderStatusRequest request) {
        // 1. find the order
        Order order = orderRepository.findAndLockById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        // 2. is this change allowed?
        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = request.status();
        if (!nextStatuses(oldStatus).contains(newStatus)) {
            throw new ConflictException("An order can't go from " + oldStatus + " to " + newStatus);
        }

        // 3. change the order
        order.setStatus(newStatus);
        if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(Instant.now());
        }
        if (newStatus == OrderStatus.CANCELLED) {
            putStockBack(order);
            couponService.release(order);
            paymentService.closeUnpaid(order);
        }
        // the customer refused the parcel: the driver received no money
        if (oldStatus == OrderStatus.SHIPPED && newStatus == OrderStatus.RETURNED) {
            paymentService.closeUnpaid(order);
        }

        // 4. write it in the history
        OrderStatusEvent event = new OrderStatusEvent();
        event.setOrder(order);
        event.setStatus(newStatus);
        event.setNote(request.note());
        return OrderStatusEventResponse.from(orderStatusEventRepository.save(event));
    }

    // ---- helpers ----

    private List<OrderStatusEventResponse> history(Integer orderId) {
        return orderStatusEventRepository.findByOrderIdOrderByIdAsc(orderId)
                .stream().map(OrderStatusEventResponse::from).toList();
    }

    // from each status, where can the order go?
    private List<OrderStatus> nextStatuses(OrderStatus current) {
        return switch (current) {
            case PENDING -> List.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED);
            case CONFIRMED -> List.of(OrderStatus.PREPARING, OrderStatus.CANCELLED);
            case PREPARING -> List.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED);
            case SHIPPED -> List.of(OrderStatus.DELIVERED, OrderStatus.RETURNED);
            case DELIVERED -> List.of(OrderStatus.RETURNED);
            case CANCELLED, RETURNED, REFUNDED -> List.of();
        };
    }

    private void putStockBack(Order order) {
        for (OrderItem item : orderItemRepository.findByOrderIdOrderByIdAsc(order.getId())) {
            if (item.getSku() != null) {
                stockMovementService.cancelSale(item.getSku(), item.getQuantity(), order);
            }
        }
    }
}
