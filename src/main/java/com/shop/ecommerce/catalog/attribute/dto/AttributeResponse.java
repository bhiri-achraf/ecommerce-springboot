package com.shop.ecommerce.catalog.attribute.dto;

import com.shop.ecommerce.catalog.attribute.entity.Attribute;
import com.shop.ecommerce.catalog.attribute.entity.AttributeKind;

public record AttributeResponse(
        Integer id, String name, AttributeKind kind, int position, boolean visible
) {

    public static AttributeResponse from(Attribute attribute){
        return new AttributeResponse(attribute.getId(), attribute.getName(), attribute.getKind(), attribute.getPosition(), attribute.isVisible());
    }
}
