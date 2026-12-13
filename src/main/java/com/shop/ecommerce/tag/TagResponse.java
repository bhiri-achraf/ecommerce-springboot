package com.shop.ecommerce.tag;

public record TagResponse(
      Integer id,  String label, String slug
) {

    public static TagResponse from(Tag tag){
        return  new TagResponse(tag.getId(), tag.getLabel(), tag.getSlug());
    }
}
