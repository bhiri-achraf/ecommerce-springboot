package com.shop.ecommerce.catalog.unit.controller;

import com.shop.ecommerce.catalog.unit.dto.UnitRequest;
import com.shop.ecommerce.catalog.unit.dto.UnitResponse;
import com.shop.ecommerce.catalog.unit.service.UnitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/units")
public class UnitController {

    private final UnitService unitService;

    public UnitController(UnitService unitService) {
        this.unitService = unitService;
    }

    @GetMapping
    public List<UnitResponse> findAll() {
        return unitService.findAll();
    }

    @GetMapping("/{id}")
    public UnitResponse findById(@PathVariable Integer id) {
        return unitService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnitResponse create(@Valid @RequestBody UnitRequest request) {
        return unitService.create(request);
    }

    @PutMapping("/{id}")
    public UnitResponse update(@PathVariable Integer id, @Valid @RequestBody UnitRequest request) {
        return unitService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        unitService.delete(id);
    }
}
