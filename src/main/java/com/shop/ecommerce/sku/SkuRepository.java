package com.shop.ecommerce.sku;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkuRepository extends JpaRepository<Sku, Integer> {
    List<Sku> findByProductIdOrderByCodeAsc(Integer productId);
    Optional<Sku> findByIdAndProductId(Integer id, Integer productId);
    List<Sku> findByProductIdAndActiveTrueOrderByPriceHtAscIdAsc(Integer productId);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);
}
