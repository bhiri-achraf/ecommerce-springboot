package com.shop.ecommerce.content.slider.dto;

import com.shop.ecommerce.content.slider.entity.Slider;


public record SlideResponse(
        int id,String title,String description,String imageUrl,String linkUrl,int position,boolean visible
) {
    public static SlideResponse from(Slider slider){
        return new SlideResponse(
                slider.getId(),
                slider.getTitle(),
                slider.getDescription(),
                slider.getImageUrl(),
                slider.getLinkUrl(),
                slider.getPosition(),
                slider.isVisible()
        );
    }
}
