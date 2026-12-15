package com.shop.ecommerce.catalog.attribute.dto;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;

public record AttributeValueResponse(
        Integer id, Integer attributeId, String label, String colorCode, int position) {
    public static AttributeValueResponse from(AttributeValue a) {
        return new AttributeValueResponse(a.getId(), a.getAttribute().getId(), a.getLabel(), a.getColorCode(), a.getPosition());
    }
}
