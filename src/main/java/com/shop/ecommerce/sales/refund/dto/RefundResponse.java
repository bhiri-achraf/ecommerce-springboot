package com.shop.ecommerce.sales.refund.dto;

import com.shop.ecommerce.sales.refund.entity.Refund;
import com.shop.ecommerce.sales.refund.entity.RefundStatus;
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
