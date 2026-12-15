package com.shop.ecommerce.sales.refund.service;

import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.sales.order.entity.Order;
import com.shop.ecommerce.sales.order.entity.OrderStatus;
import com.shop.ecommerce.sales.order.entity.OrderStatusEvent;
import com.shop.ecommerce.sales.order.repository.OrderRepository;
import com.shop.ecommerce.sales.order.repository.OrderStatusEventRepository;
import com.shop.ecommerce.sales.payment.entity.Payment;
import com.shop.ecommerce.sales.payment.entity.PaymentStatus;
import com.shop.ecommerce.sales.payment.repository.PaymentRepository;
import com.shop.ecommerce.sales.refund.dto.RefundRequest;
import com.shop.ecommerce.sales.refund.dto.RefundResponse;
import com.shop.ecommerce.sales.refund.entity.Refund;
import com.shop.ecommerce.sales.refund.entity.RefundStatus;
import com.shop.ecommerce.sales.refund.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusEventRepository orderStatusEventRepository;

    public RefundService(RefundRepository refundRepository,
                         PaymentRepository paymentRepository,
                         OrderRepository orderRepository,
                         OrderStatusEventRepository orderStatusEventRepository) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderStatusEventRepository = orderStatusEventRepository;
    }

    public List<RefundResponse> findByOrder(Integer orderId) {
        Payment payment = getPaymentOrThrow(orderId);
        return refundRepository.findByPaymentIdOrderByIdAsc(payment.getId())
                .stream().map(RefundResponse::from).toList();
    }

    // admin button: I gave this money back (it doesn't send money, it writes it down)
    @Transactional
    public RefundResponse create(Integer orderId, RefundRequest request) {
        // 1. find the order and its payment
        Order order = orderRepository.findAndLockById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        Payment payment = getPaymentOrThrow(orderId);
        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new ConflictException("This payment can't be refunded: it is " + payment.getStatus());
        }

        // 2. never give back more than the customer paid
        long left = payment.getAmount() - alreadyRefunded(payment);
        if (request.amount() > left) {
            throw new ConflictException("You can refund " + left + " millimes at most");
        }

        // 3. save the refund
        Refund refund = new Refund();
        refund.setPayment(payment);
        refund.setAmount(request.amount());
        refund.setReason(request.reason());
        refund.setProviderRef(request.providerRef());
        refund.setStatus(RefundStatus.COMPLETED);
        refundRepository.save(refund);

        // 4. everything is given back
        if (request.amount() == left) {
            payment.setStatus(PaymentStatus.REFUNDED);
            closeOrder(order);
        }
        return RefundResponse.from(refund);
    }

    // a cancelled or returned order becomes REFUNDED; a delivered order that is kept stays DELIVERED
    private void closeOrder(Order order) {
        if (order.getStatus() != OrderStatus.CANCELLED && order.getStatus() != OrderStatus.RETURNED) {
            return;
        }
        order.setStatus(OrderStatus.REFUNDED);
        OrderStatusEvent event = new OrderStatusEvent();
        event.setOrder(order);
        event.setStatus(OrderStatus.REFUNDED);
        orderStatusEventRepository.save(event);
    }

    private long alreadyRefunded(Payment payment) {
        return refundRepository.findByPaymentIdOrderByIdAsc(payment.getId())
                .stream()
                .filter(refund -> refund.getStatus() != RefundStatus.FAILED)
                .mapToLong(Refund::getAmount)
                .sum();
    }

    private Payment getPaymentOrThrow(Integer orderId) {
        return paymentRepository.findFirstByOrderIdOrderByIdDesc(orderId)
                .orElseThrow(() -> new NotFoundException("No payment for order: " + orderId));
    }
}
