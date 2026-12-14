package com.shop.ecommerce.payment;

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
