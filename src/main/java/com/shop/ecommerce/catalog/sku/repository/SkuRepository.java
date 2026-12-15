package com.shop.ecommerce.catalog.sku.repository;

import com.shop.ecommerce.catalog.sku.entity.Sku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SkuRepository extends JpaRepository<Sku, Integer> {
    List<Sku> findByProductIdOrderByCodeAsc(Integer productId);
    List<Sku> findByProductIdInAndActiveTrueOrderByCodeAsc(Collection<Integer> productIds);
    Optional<Sku> findByIdAndProductId(Integer id, Integer productId);
    List<Sku> findByProductIdAndActiveTrueOrderByPriceHtAscIdAsc(Integer productId);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);
    // is this value (Red), or any value of this attribute (Color), on a SKU? turned-off SKUs count too
    boolean existsByValuesId(Integer valueId);
    boolean existsByValuesAttributeId(Integer attributeId);

    // +10 adds, -2 removes; never below 0. IN_STOCK and OUT_OF_STOCK follow the new quantity.
    // Don't call it directly: StockMovementService also writes the history.
    @Modifying
    @Query("""
            UPDATE Sku s
            SET s.stockQuantity = s.stockQuantity + :quantity,
                s.availability = CASE
                    WHEN s.availability NOT IN (com.shop.ecommerce.catalog.sku.entity.SkuAvailability.IN_STOCK,
                                                com.shop.ecommerce.catalog.sku.entity.SkuAvailability.OUT_OF_STOCK) THEN s.availability
                    WHEN s.stockQuantity + :quantity > 0 THEN com.shop.ecommerce.catalog.sku.entity.SkuAvailability.IN_STOCK
                    ELSE com.shop.ecommerce.catalog.sku.entity.SkuAvailability.OUT_OF_STOCK
                END
            WHERE s.id = :id AND s.stockQuantity + :quantity >= 0
            """)
    int changeStock(Integer id, int quantity);
}
