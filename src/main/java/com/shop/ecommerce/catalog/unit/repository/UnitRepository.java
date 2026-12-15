package com.shop.ecommerce.catalog.unit.repository;

import com.shop.ecommerce.catalog.unit.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnitRepository extends JpaRepository<Unit, Integer> {
    List<Unit> findAllByOrderByLabelAsc();
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);
}
