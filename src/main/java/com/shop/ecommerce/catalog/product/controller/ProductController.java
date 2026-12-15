package com.shop.ecommerce.catalog.product.controller;

import com.shop.ecommerce.catalog.product.dto.ProductListItem;
import com.shop.ecommerce.catalog.product.dto.ProductRequest;
import com.shop.ecommerce.catalog.product.dto.ProductResponse;
import com.shop.ecommerce.catalog.product.dto.ProductStats;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.product.entity.StockLevel;
import com.shop.ecommerce.catalog.product.service.ProductService;
import com.shop.ecommerce.common.web.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // /api/admin/products?search=shirt&status=ACTIVE&categoryId=2&stock=LOW_STOCK&page=0&size=10&sort=label,asc
    @GetMapping
    public PageResponse<ProductListItem> findAll(@RequestParam(defaultValue = "") String search,
                                                 @RequestParam(required = false) ProductStatus status,
                                                 @RequestParam(required = false) Integer categoryId,
                                                 @RequestParam(required = false) StockLevel stock,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) String sort) {
        return productService.findAdmin(search, status, categoryId, stock, page, size, sort);
    }

    @GetMapping("/stats")
    public ProductStats stats() {
        return productService.stats();
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable Integer id) {
        return productService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable Integer id) {
        productService.archive(id);
    }
}