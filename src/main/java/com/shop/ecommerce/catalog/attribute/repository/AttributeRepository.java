package com.shop.ecommerce.catalog.attribute.repository;

import com.shop.ecommerce.catalog.attribute.entity.Attribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeRepository extends JpaRepository<Attribute,Integer> {
    List<Attribute> findAllByOrderByPositionAscNameAsc();
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Integer id);
}
