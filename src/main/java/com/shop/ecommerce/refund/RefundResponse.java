package com.shop.ecommerce.refund;

import java.time.Instant;

public record RefundResponse(
        Integer id,
        Integer paymentId,
        long amount,
        String reason,
        RefundStatus status,
        String providerRef,
        Instant createdAt
) {
    public static RefundResponse from(Refund refund) {
        return new RefundResponse(
                refund.getId(),
                refund.getPayment().getId(),
                refund.getAmount(),
                refund.getReason(),
                refund.getStatus(),
                refund.getProviderRef(),
                refund.getCreatedAt()
        );
    }
}
