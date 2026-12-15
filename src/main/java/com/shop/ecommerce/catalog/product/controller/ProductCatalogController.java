package com.shop.ecommerce.catalog.product.controller;

import com.shop.ecommerce.catalog.product.dto.ProductResponse;
import com.shop.ecommerce.catalog.product.service.ProductService;
import com.shop.ecommerce.common.web.PageResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductCatalogController {

    private final ProductService productService;

    public ProductCatalogController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public PageResponse<ProductResponse> search(@RequestParam(required = false) Integer categoryId,
                                                @RequestParam(defaultValue = "") String search,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return productService.findPublic(categoryId, search, page, size);
    }

    @GetMapping("/{slug}")
    public ProductResponse findBySlug(@PathVariable String slug) {
        return productService.findPublicBySlug(slug);
    }
}
