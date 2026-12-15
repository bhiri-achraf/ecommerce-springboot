package com.shop.ecommerce.catalog.stock.dto;

import com.shop.ecommerce.catalog.stock.entity.StockMovement;
import com.shop.ecommerce.catalog.stock.entity.StockMovementReason;
import java.time.Instant;

public record StockMovementResponse(
        Integer id,
        Integer skuId,
        int quantity,
        StockMovementReason reason,
        Integer orderId,
        String note,
        Instant createdAt
) {
    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getSku().getId(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getOrder() == null ? null : movement.getOrder().getId(),
                movement.getNote(),
                movement.getCreatedAt()
        );
    }
}
