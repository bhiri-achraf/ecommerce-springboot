package com.shop.ecommerce.stockMovement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    List<StockMovement> findBySkuIdOrderByIdDesc(Integer skuId);
}
