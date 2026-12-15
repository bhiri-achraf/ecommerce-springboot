package com.shop.ecommerce.catalog.sku.dto;

import com.shop.ecommerce.catalog.attribute.dto.AttributeValueResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.entity.SkuAvailability;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

public record SkuResponse(
        Integer id, Integer productId, String code, String barcode,
        long priceHt, BigDecimal tvaRate, BigDecimal discountRate, long priceTtc,
        int stockQuantity, SkuAvailability availability, boolean allowOrder, boolean active,
        List<AttributeValueResponse> values
) {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public static SkuResponse from(Sku s) {
        return new SkuResponse(
                s.getId(), s.getProduct().getId(), s.getCode(), s.getBarcode(),
                s.getPriceHt(), s.getTvaRate(), s.getDiscountRate(), priceTtc(s),
                s.getStockQuantity(), s.getAvailability(), s.isAllowOrder(), s.isActive(),
                s.getValues().stream().map(AttributeValueResponse::from)
                        .sorted(Comparator.comparing(AttributeValueResponse::attributeId)).toList()
        );
    }

    // what the customer pays: remove the discount, add the TVA, round to 1 millime
    public static long priceTtc(Sku s) {
        BigDecimal discount = s.getDiscountRate() == null ? BigDecimal.ZERO : s.getDiscountRate();
        return BigDecimal.valueOf(s.getPriceHt())
                .multiply(HUNDRED.subtract(discount)).divide(HUNDRED)
                .multiply(HUNDRED.add(s.getTvaRate())).divide(HUNDRED)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
