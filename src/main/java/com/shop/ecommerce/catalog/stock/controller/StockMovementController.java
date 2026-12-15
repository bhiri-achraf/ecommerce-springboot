package com.shop.ecommerce.catalog.stock.controller;

import com.shop.ecommerce.catalog.stock.dto.StockMovementRequest;
import com.shop.ecommerce.catalog.stock.dto.StockMovementResponse;
import com.shop.ecommerce.catalog.stock.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/skus/{skuId}/stock")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @GetMapping
    public List<StockMovementResponse> findBySku(@PathVariable Integer skuId) {
        return stockMovementService.findBySku(skuId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse create(@PathVariable Integer skuId,
                                        @Valid @RequestBody StockMovementRequest request) {
        return stockMovementService.create(skuId, request);
    }
}
