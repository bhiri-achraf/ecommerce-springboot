package com.shop.ecommerce.catalog.attribute.service;

import com.shop.ecommerce.catalog.attribute.dto.AttributeValueRequest;
import com.shop.ecommerce.catalog.attribute.dto.AttributeValueResponse;
import com.shop.ecommerce.catalog.attribute.entity.Attribute;
import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.attribute.repository.AttributeRepository;
import com.shop.ecommerce.catalog.attribute.repository.AttributeValueRepository;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AttributeValueService {

    private final AttributeValueRepository valueRepository;
    private final AttributeRepository attributeRepository;
    private final SkuRepository skuRepository;

    public AttributeValueService(AttributeValueRepository valueRepository, AttributeRepository attributeRepository,
                                 SkuRepository skuRepository) {
        this.valueRepository = valueRepository;
        this.attributeRepository = attributeRepository;
        this.skuRepository = skuRepository;
    }

    // check the attribute exists -> list its values
    public List<AttributeValueResponse> findAll(Integer attributeId) {
        getAttributeOrThrow(attributeId);
        return valueRepository.findByAttributeIdOrderByPositionAscLabelAsc(attributeId)
                .stream()
                .map(AttributeValueResponse::from)
                .toList();
    }

    public AttributeValueResponse findById(Integer attributeId, Integer id) {
        return AttributeValueResponse.from(getOrThrow(attributeId, id));
    }

    // load the parent -> check the label -> new object -> link to parent -> fill -> save
    @Transactional
    public AttributeValueResponse create(Integer attributeId, AttributeValueRequest request) {
        Attribute attribute = getAttributeOrThrow(attributeId);
        if (valueRepository.existsByAttributeIdAndLabel(attributeId, request.label())) {
            throw new ConflictException("Label already used: " + request.label());
        }
        AttributeValue value = new AttributeValue();
        value.setAttribute(attribute);
        apply(value, request);
        return AttributeValueResponse.from(valueRepository.save(value));
    }

    // load the value -> check the OTHERS in this attribute -> fill
    @Transactional
    public AttributeValueResponse update(Integer attributeId, Integer id, AttributeValueRequest request) {
        AttributeValue value = getOrThrow(attributeId, id);
        if (valueRepository.existsByAttributeIdAndLabelAndIdNot(attributeId, request.label(), id)) {
            throw new ConflictException("Label already used: " + request.label());
        }
        apply(value, request);
        return AttributeValueResponse.from(value);
    }

    @Transactional
    public void delete(Integer attributeId, Integer id) {
        AttributeValue value = getOrThrow(attributeId, id);
        // the database would quietly remove it from the SKUs (ON DELETE CASCADE): "Red / 42" would become "42"
        if (skuRepository.existsByValuesId(id)) {
            throw new ConflictException("Value used by a product variant: " + value.getLabel());
        }
        valueRepository.delete(value);
    }

    // the attribute is not here: a value never changes parent
    private void apply(AttributeValue value, AttributeValueRequest request) {
        value.setLabel(request.label());
        value.setColorCode(request.colorCode());
        value.setPosition(request.position() == null ? 0 : request.position());
    }

    private Attribute getAttributeOrThrow(Integer attributeId) {
        return attributeRepository.findById(attributeId)
                .orElseThrow(() -> new NotFoundException("Attribute not found: " + attributeId));
    }

    // finds the value only if it belongs to this attribute
    private AttributeValue getOrThrow(Integer attributeId, Integer id) {
        return valueRepository.findByIdAndAttributeId(id, attributeId)
                .orElseThrow(() -> new NotFoundException("Value not found: " + id));
    }
}