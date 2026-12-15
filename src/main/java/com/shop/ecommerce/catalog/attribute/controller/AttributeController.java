package com.shop.ecommerce.catalog.attribute.controller;

import com.shop.ecommerce.catalog.attribute.dto.AttributeRequest;
import com.shop.ecommerce.catalog.attribute.dto.AttributeResponse;
import com.shop.ecommerce.catalog.attribute.service.AttributeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/attributes")
public class AttributeController {

    private final AttributeService attributeService;

    public AttributeController(AttributeService attributeService) {
        this.attributeService = attributeService;
    }

    @GetMapping
    public List<AttributeResponse> findAll() {
        return attributeService.findAll();
    }

    @GetMapping("/{id}")
    public AttributeResponse findById(@PathVariable Integer id) {
        return attributeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttributeResponse create(@Valid @RequestBody AttributeRequest request) {
        return attributeService.create(request);
    }

    @PutMapping("/{id}")
    public AttributeResponse update(@PathVariable Integer id, @Valid @RequestBody AttributeRequest request) {
        return attributeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        attributeService.delete(id);
    }
}