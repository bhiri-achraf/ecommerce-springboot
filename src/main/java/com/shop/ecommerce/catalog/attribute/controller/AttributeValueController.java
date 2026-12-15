package com.shop.ecommerce.catalog.attribute.controller;

import com.shop.ecommerce.catalog.attribute.dto.AttributeValueRequest;
import com.shop.ecommerce.catalog.attribute.dto.AttributeValueResponse;
import com.shop.ecommerce.catalog.attribute.service.AttributeValueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/attributes/{attributeId}/values")
public class AttributeValueController {

    private final AttributeValueService valueService;

    public AttributeValueController(AttributeValueService valueService) {
        this.valueService = valueService;
    }

    @GetMapping
    public List<AttributeValueResponse> findAll(@PathVariable Integer attributeId) {
        return valueService.findAll(attributeId);
    }

    @GetMapping("/{id}")
    public AttributeValueResponse findById(@PathVariable Integer attributeId, @PathVariable Integer id) {
        return valueService.findById(attributeId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttributeValueResponse create(@PathVariable Integer attributeId,
                                         @Valid @RequestBody AttributeValueRequest request) {
        return valueService.create(attributeId, request);
    }

    @PutMapping("/{id}")
    public AttributeValueResponse update(@PathVariable Integer attributeId,
                                         @PathVariable Integer id,
                                         @Valid @RequestBody AttributeValueRequest request) {
        return valueService.update(attributeId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer attributeId, @PathVariable Integer id) {
        valueService.delete(attributeId, id);
    }
}