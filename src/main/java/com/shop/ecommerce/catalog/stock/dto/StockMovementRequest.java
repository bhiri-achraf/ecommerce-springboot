package com.shop.ecommerce.catalog.stock.dto;

import com.shop.ecommerce.catalog.stock.entity.StockMovementReason;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StockMovementRequest(
        @NotNull Integer quantity,
        @NotNull StockMovementReason reason,
        @Size(max = 255) String note
) {
    // SALE and CANCELLATION are written by the orders, not by the admin
    @AssertTrue(message = "choose RESTOCK, RETURN or ADJUSTMENT")
    public boolean isReasonAllowed() {
        return reason != StockMovementReason.SALE && reason != StockMovementReason.CANCELLATION;
    }

    // a delivery or a return brings pieces in; only an adjustment can remove some
    @AssertTrue(message = "must be positive (only an ADJUSTMENT can be negative), and not 0")
    public boolean isQuantityValid() {
        if (quantity == null) return true;
        return reason == StockMovementReason.ADJUSTMENT ? quantity != 0 : quantity > 0;
    }
}
