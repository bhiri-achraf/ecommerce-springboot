package com.shop.ecommerce.catalog.stock.repository;

import com.shop.ecommerce.catalog.stock.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    List<StockMovement> findBySkuIdOrderByIdDesc(Integer skuId);
}
