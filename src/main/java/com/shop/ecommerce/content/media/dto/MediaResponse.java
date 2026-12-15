package com.shop.ecommerce.content.media.dto;

import com.shop.ecommerce.common.entity.BaseEntity;
import com.shop.ecommerce.content.media.entity.Media;
import com.shop.ecommerce.content.media.entity.MediaKind;


public record MediaResponse(
        Integer id, MediaKind kind, String url, String alt, int position,
        Integer productId, Integer attributeValueId, Integer categoryId, String ownerLabel
) {
    public static MediaResponse from(Media m) {
        return new MediaResponse(
                m.getId(), m.getKind(), m.getUrl(), m.getAlt(), m.getPosition(),
                idOf(m.getProduct()), idOf(m.getAttributeValue()), idOf(m.getCategory()), ownerLabel(m)
        );
    }

    // the name of what the file belongs to, for the admin table
    private static String ownerLabel(Media m) {
        if (m.getProduct() != null) return m.getProduct().getLabel();
        if (m.getCategory() != null) return m.getCategory().getLabel();
        if (m.getAttributeValue() != null) return m.getAttributeValue().getLabel();
        return null;
    }

    // two of the three owners are always null
    private static Integer idOf(BaseEntity owner) {
        return owner == null ? null : owner.getId();
    }
}
