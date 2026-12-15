package com.shop.ecommerce.catalog.unit.service;

import com.shop.ecommerce.catalog.unit.dto.UnitRequest;
import com.shop.ecommerce.catalog.unit.dto.UnitResponse;
import com.shop.ecommerce.catalog.unit.entity.Unit;
import com.shop.ecommerce.catalog.unit.repository.UnitRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UnitService {
    private final UnitRepository unitRepository;

    public UnitService(UnitRepository unitRepository) {
        this.unitRepository = unitRepository;
    }

    public List<UnitResponse> findAll() {
        return unitRepository.findAllByOrderByLabelAsc().stream().map(UnitResponse::from).toList();
    }

    public UnitResponse findById(Integer id) {
        return UnitResponse.from(getOrThrow(id));
    }

    @Transactional
    public UnitResponse create(UnitRequest request) {
        if (unitRepository.existsByCode(request.code())) {
            throw new ConflictException("Code already used: " + request.code());
        }
        Unit unit = new Unit();
        apply(unit, request);
        return UnitResponse.from(unitRepository.save(unit));
    }

    @Transactional
    public UnitResponse update(Integer id, UnitRequest request) {
        Unit unit = getOrThrow(id);
        if (unitRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw new ConflictException("Code already used: " + request.code());
        }
        apply(unit, request);
        return UnitResponse.from(unit);
    }

    @Transactional
    public void delete(Integer id) {
        unitRepository.delete(getOrThrow(id));
    }

    private void apply(Unit unit, UnitRequest request) {
        unit.setCode(request.code());
        unit.setLabel(request.label());
        unit.setMinimalQuantity(request.minimalQuantity());
    }

    private Unit getOrThrow(Integer id) {
        return unitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Unit not found: " + id));
    }
}
