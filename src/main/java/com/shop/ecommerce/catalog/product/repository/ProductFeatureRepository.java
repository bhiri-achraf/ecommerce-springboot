package com.shop.ecommerce.catalog.product.repository;

import com.shop.ecommerce.catalog.product.entity.ProductFeature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductFeatureRepository  extends JpaRepository<ProductFeature,Integer> {
    List<ProductFeature> findByProductIdOrderByPositionAscIdAsc(Integer productId);
    Optional<ProductFeature> findByIdAndProductId(Integer id, Integer productId);
}
