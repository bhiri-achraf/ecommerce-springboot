package com.shop.ecommerce.attribute;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeRepository extends JpaRepository<Attribute,Integer> {
    List<Attribute> findAllByOrderByPositionAscNameAsc();
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Integer id);
}
