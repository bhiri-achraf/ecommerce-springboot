package com.shop.ecommerce.catalog.sku.dto;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.entity.SkuAvailability;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

// what customers see: no exact stock, no barcode
public record PublicSkuResponse(
        Integer id, String code, long priceHt, BigDecimal tvaRate, BigDecimal discountRate, long priceTtc,
        SkuAvailability availability, boolean canOrder, List<Option> options
) {
    // e.g. attribute = "Color", label = "Red"
    public record Option(Integer valueId, String attribute, String label, String colorCode) {
        static Option from(AttributeValue v) {
            return new Option(v.getId(), v.getAttribute().getName(), v.getLabel(), v.getColorCode());
        }
    }

    public static PublicSkuResponse from(Sku s) {
        return new PublicSkuResponse(
                s.getId(), s.getCode(), s.getPriceHt(), s.getTvaRate(), s.getDiscountRate(), SkuResponse.priceTtc(s),
                s.getAvailability(), s.isAllowOrder() && s.getAvailability() != SkuAvailability.OUT_OF_STOCK,
                s.getValues().stream().map(Option::from).sorted(Comparator.comparing(Option::attribute)).toList()
        );
    }
}
