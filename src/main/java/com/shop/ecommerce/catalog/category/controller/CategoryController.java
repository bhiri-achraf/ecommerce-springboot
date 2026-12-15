package com.shop.ecommerce.catalog.category.controller;

import com.shop.ecommerce.catalog.category.dto.CategoryRequest;
import com.shop.ecommerce.catalog.category.dto.CategoryResponse;
import com.shop.ecommerce.catalog.category.dto.CategoryTreeResponse;
import com.shop.ecommerce.catalog.category.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping("/categories/tree")
    public List<CategoryTreeResponse> tree() { return service.tree(); }

    @GetMapping("/admin/categories")
    public List<CategoryResponse> findAll() { return service.findAll(); }

    @GetMapping("/admin/categories/{id}")
    public CategoryResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping("/admin/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) { return service.create(request); }

    @PutMapping("/admin/categories/{id}")
    public CategoryResponse update(@PathVariable Integer id, @Valid @RequestBody CategoryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/admin/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) { service.delete(id); }
}