package com.shop.ecommerce.sku;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SkuRepository extends JpaRepository<Sku, Integer> {
    List<Sku> findByProductIdOrderByCodeAsc(Integer productId);
    Optional<Sku> findByIdAndProductId(Integer id, Integer productId);
    List<Sku> findByProductIdAndActiveTrueOrderByPriceHtAscIdAsc(Integer productId);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);

    @Modifying
    @Query("update Sku s set s.stockQuantity = s.stockQuantity - :quantity where s.id = :id and s.stockQuantity >= :quantity")
    int takeStock(Integer id, int quantity);
}