package com.shop.ecommerce.catalog.tag.dto;

import com.shop.ecommerce.catalog.tag.entity.Tag;

public record TagResponse(
      Integer id,  String label, String slug
) {

    public static TagResponse from(Tag tag){
        return  new TagResponse(tag.getId(), tag.getLabel(), tag.getSlug());
    }
}
