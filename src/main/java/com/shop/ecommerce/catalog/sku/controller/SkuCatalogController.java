package com.shop.ecommerce.catalog.sku.controller;

import com.shop.ecommerce.catalog.sku.dto.PublicSkuResponse;
import com.shop.ecommerce.catalog.sku.service.SkuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{slug}/skus")
@RequiredArgsConstructor
public class SkuCatalogController {
    private final SkuService skuService;

    @GetMapping
    public List<PublicSkuResponse> findPublic(@PathVariable String slug) {
        return skuService.findPublic(slug);
    }
}
