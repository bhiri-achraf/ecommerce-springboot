package com.shop.ecommerce.catalog.attribute.repository;

import com.shop.ecommerce.catalog.attribute.entity.Attribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttributeRepository extends JpaRepository<Attribute,Integer> {
    List<Attribute> findAllByOrderByPositionAscNameAsc();
    boolean existsByName(String name);
    Optional<Attribute> findByName(String name);
    boolean existsByNameAndIdNot(String name, Integer id);
}
