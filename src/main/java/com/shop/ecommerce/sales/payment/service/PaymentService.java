package com.shop.ecommerce.sales.payment.service;

import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.sales.order.entity.Order;
import com.shop.ecommerce.sales.order.repository.OrderRepository;
import com.shop.ecommerce.sales.payment.dto.PaymentPaidRequest;
import com.shop.ecommerce.sales.payment.dto.PaymentResponse;
import com.shop.ecommerce.sales.payment.entity.Payment;
import com.shop.ecommerce.sales.payment.entity.PaymentProvider;
import com.shop.ecommerce.sales.payment.entity.PaymentStatus;
import com.shop.ecommerce.sales.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // admin
    public PaymentResponse findByOrder(Integer orderId) {
        return PaymentResponse.from(getPaymentOrThrow(orderId));
    }

    // customer: only their own order
    public PaymentResponse findByUserAndOrder(Integer userId, Integer orderId) {
        orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        return PaymentResponse.from(getPaymentOrThrow(orderId));
    }

    // Buy: the customer still has to pay
    @Transactional
    public void start(Order order, PaymentProvider provider) {
        // no bank is connected yet, so nobody could pay this order
        if (provider == PaymentProvider.CARD) {
            throw new ConflictException("Card payment is not available yet");
        }
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setProvider(provider);
        payment.setAmount(order.getGrandTotal());
        paymentRepository.save(payment);
    }

    // admin button: I received the money (cash from the driver, or the bank transfer)
    @Transactional
    public PaymentResponse markPaid(Integer orderId, PaymentPaidRequest request) {
        lockOrder(orderId);
        Payment payment = getPaymentOrThrow(orderId);
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ConflictException("This payment is already " + payment.getStatus());
        }
        payment.setStatus(PaymentStatus.PAID);
        payment.setProviderRef(request.providerRef());
        return PaymentResponse.from(payment);
    }

    // the order stops before it was paid: nothing to receive anymore
    @Transactional
    public void closeUnpaid(Order order) {
        paymentRepository.findFirstByOrderIdOrderByIdDesc(order.getId())
                .filter(payment -> payment.getStatus() == PaymentStatus.PENDING)
                .ifPresent(payment -> payment.setStatus(PaymentStatus.FAILED));
    }

    // two clicks at the same time wait for each other here
    private void lockOrder(Integer orderId) {
        orderRepository.findAndLockById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }

    private Payment getPaymentOrThrow(Integer orderId) {
        return paymentRepository.findFirstByOrderIdOrderByIdDesc(orderId)
                .orElseThrow(() -> new NotFoundException("No payment for order: " + orderId));
    }
}
