package com.shop.ecommerce.catalog.stock.service;

import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.catalog.stock.dto.StockMovementRequest;
import com.shop.ecommerce.catalog.stock.dto.StockMovementResponse;
import com.shop.ecommerce.catalog.stock.entity.StockMovement;
import com.shop.ecommerce.catalog.stock.entity.StockMovementReason;
import com.shop.ecommerce.catalog.stock.repository.StockMovementRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.sales.order.entity.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// the only place that changes the stock: each change also writes a line in the history
@Service
@Transactional(readOnly = true)
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final SkuRepository skuRepository;

    public StockMovementService(StockMovementRepository stockMovementRepository, SkuRepository skuRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.skuRepository = skuRepository;
    }

    // admin: why does the stock say 3?
    public List<StockMovementResponse> findBySku(Integer skuId) {
        getSkuOrThrow(skuId);
        return stockMovementRepository.findBySkuIdOrderByIdDesc(skuId)
                .stream().map(StockMovementResponse::from).toList();
    }

    // admin button: a delivery arrived, something is broken...
    @Transactional
    public StockMovementResponse create(Integer skuId, StockMovementRequest request) {
        Sku sku = getSkuOrThrow(skuId);
        return StockMovementResponse.from(
                move(sku, request.quantity(), request.reason(), null, request.note()));
    }

    // Buy: the pieces go out
    @Transactional
    public void sell(Sku sku, int quantity, Order order) {
        move(sku, -quantity, StockMovementReason.SALE, order, null);
    }

    // the order is cancelled: the pieces come back
    @Transactional
    public void cancelSale(Sku sku, int quantity, Order order) {
        move(sku, quantity, StockMovementReason.CANCELLATION, order, null);
    }

    private StockMovement move(Sku sku, int quantity, StockMovementReason reason, Order order, String note) {
        // 0 = nothing changed, because the stock would go below 0
        if (skuRepository.changeStock(sku.getId(), quantity) == 0) {
            throw new ConflictException("Not enough stock for " + sku.getCode());
        }
        StockMovement movement = new StockMovement();
        movement.setSku(sku);
        movement.setQuantity(quantity);
        movement.setReason(reason);
        movement.setOrder(order);
        movement.setNote(note);
        return stockMovementRepository.save(movement);
    }

    private Sku getSkuOrThrow(Integer skuId) {
        return skuRepository.findById(skuId)
                .orElseThrow(() -> new NotFoundException("SKU not found: " + skuId));
    }
}
