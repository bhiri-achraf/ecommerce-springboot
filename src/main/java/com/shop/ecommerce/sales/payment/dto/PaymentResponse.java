package com.shop.ecommerce.sales.payment.dto;

import com.shop.ecommerce.sales.payment.entity.Payment;
import com.shop.ecommerce.sales.payment.entity.PaymentProvider;
import com.shop.ecommerce.sales.payment.entity.PaymentStatus;
import java.time.Instant;

public record PaymentResponse(
        Integer id,
        Integer orderId,
        PaymentProvider provider,
        PaymentStatus status,
        long amount,
        String providerRef,
        Instant createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getProvider(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getProviderRef(),
                payment.getCreatedAt()
        );
    }
}
