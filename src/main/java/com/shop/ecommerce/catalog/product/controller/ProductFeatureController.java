package com.shop.ecommerce.catalog.product.controller;

import com.shop.ecommerce.catalog.product.dto.ProductFeatureRequest;
import com.shop.ecommerce.catalog.product.dto.ProductFeatureResponse;
import com.shop.ecommerce.catalog.product.service.ProductFeatureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products/{productId}/features")
@RequiredArgsConstructor()
public class ProductFeatureController {

    private final ProductFeatureService featureService;

    @GetMapping
    public List<ProductFeatureResponse> findAll(@PathVariable Integer productId) {
        return featureService.findAll(productId);
    }

    @GetMapping("/{id}")
    public ProductFeatureResponse findById(@PathVariable Integer productId, @PathVariable Integer id) {
        return featureService.findById(productId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductFeatureResponse create(@PathVariable Integer productId,
                                         @Valid @RequestBody ProductFeatureRequest request) {
        return featureService.create(productId, request);
    }

    @PutMapping("/{id}")
    public ProductFeatureResponse update(@PathVariable Integer productId,
                                         @PathVariable Integer id,
                                         @Valid @RequestBody ProductFeatureRequest request) {
        return featureService.update(productId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer productId, @PathVariable Integer id) {
        featureService.delete(productId, id);
    }
}