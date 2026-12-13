package com.shop.ecommerce.attributeValue;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttributeValueRepository extends JpaRepository<AttributeValue, Integer> {
    List<AttributeValue> findByAttributeIdOrderByPositionAscLabelAsc(Integer attributeId);
    Optional<AttributeValue> findByIdAndAttributeId(Integer id, Integer attributeId);
    boolean existsByAttributeIdAndLabel(Integer attributeId, String label);
    boolean existsByAttributeIdAndLabelAndIdNot(Integer attributeId, String label, Integer id);
}
