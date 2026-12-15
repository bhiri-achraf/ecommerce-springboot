package com.shop.ecommerce.catalog.sku.controller;

import com.shop.ecommerce.catalog.sku.dto.PublicSkuResponse;
import com.shop.ecommerce.catalog.sku.service.SkuService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{slug}/skus")
public class SkuCatalogController {
    private final SkuService skuService;

    public SkuCatalogController(SkuService skuService) {
        this.skuService = skuService;
    }

    @GetMapping
    public List<PublicSkuResponse> findPublic(@PathVariable String slug) {
        return skuService.findPublic(slug);
    }
}
