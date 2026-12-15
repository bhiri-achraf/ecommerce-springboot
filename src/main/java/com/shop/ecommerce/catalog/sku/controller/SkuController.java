package com.shop.ecommerce.catalog.sku.controller;

import com.shop.ecommerce.catalog.sku.dto.SkuRequest;
import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.service.SkuService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products/{productId}/skus")
public class SkuController {
    private final SkuService skuService;
    public SkuController(SkuService skuService) {
        this.skuService = skuService;
    }
    @GetMapping()
    public List<SkuResponse> findAll(@PathVariable Integer productId) {
        return this.skuService.findAll(productId);
    }
    @GetMapping("/{id}")
    public SkuResponse findById(@PathVariable Integer productId, @PathVariable Integer id) {
        return this.skuService.findById(productId, id);
    }
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public SkuResponse save(@PathVariable Integer productId,@Valid @RequestBody SkuRequest skuRequest) {
       return this.skuService.create(productId, skuRequest);
    }

    @PutMapping("/{id}")
    public SkuResponse update(
            @PathVariable Integer productId,
            @PathVariable Integer id,
            @Valid @RequestBody SkuRequest skuRequest
    ){
        return this.skuService.update(productId, id, skuRequest);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer productId, @PathVariable Integer id) {
        this.skuService.deactivate(productId, id);
    }

}
