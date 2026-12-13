package com.shop.ecommerce.productFeature;

public record ProductFeatureResponse(
        Integer id,Integer productId,String title,String description,int position
) {
    public static ProductFeatureResponse from(ProductFeature productFeature){
        return new ProductFeatureResponse(
                productFeature.getId(),
                productFeature.getProduct().getId(),
                productFeature.getTitle(),
                productFeature.getDescription(),
                productFeature.getPosition());
    }
}
