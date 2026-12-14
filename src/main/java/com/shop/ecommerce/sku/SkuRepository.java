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

    // +10 adds, -2 removes; never below 0. IN_STOCK and OUT_OF_STOCK follow the new quantity.
    // Don't call it directly: StockMovementService also writes the history.
    @Modifying
    @Query("""
            UPDATE Sku s
            SET s.stockQuantity = s.stockQuantity + :quantity,
                s.availability = CASE
                    WHEN s.availability NOT IN (com.shop.ecommerce.sku.SkuAvailability.IN_STOCK,
                                                com.shop.ecommerce.sku.SkuAvailability.OUT_OF_STOCK) THEN s.availability
                    WHEN s.stockQuantity + :quantity > 0 THEN com.shop.ecommerce.sku.SkuAvailability.IN_STOCK
                    ELSE com.shop.ecommerce.sku.SkuAvailability.OUT_OF_STOCK
                END
            WHERE s.id = :id AND s.stockQuantity + :quantity >= 0
            """)
    int changeStock(Integer id, int quantity);
}
