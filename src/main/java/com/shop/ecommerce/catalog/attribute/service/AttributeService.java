package com.shop.ecommerce.catalog.attribute.service;

import com.shop.ecommerce.catalog.attribute.dto.AttributeRequest;
import com.shop.ecommerce.catalog.attribute.dto.AttributeResponse;
import com.shop.ecommerce.catalog.attribute.entity.Attribute;
import com.shop.ecommerce.catalog.attribute.entity.AttributeKind;
import com.shop.ecommerce.catalog.attribute.repository.AttributeRepository;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AttributeService {

    private final AttributeRepository attributeRepository;
    private final SkuRepository skuRepository;

    public AttributeService(AttributeRepository attributeRepository, SkuRepository skuRepository) {
        this.attributeRepository = attributeRepository;
        this.skuRepository = skuRepository;
    }

    // entities from the database -> responses for the client
    public List<AttributeResponse> findAll() {
        return attributeRepository.findAllByOrderByPositionAscNameAsc()
                .stream()
                .map(AttributeResponse::from)
                .toList();
    }

    public AttributeResponse findById(Integer id) {
        return AttributeResponse.from(getOrThrow(id));
    }

    // check -> new object -> fill -> save
    @Transactional
    public AttributeResponse create(AttributeRequest request) {
        if (attributeRepository.existsByName(request.name())) {
            throw new ConflictException("Name already used: " + request.name());
        }
        Attribute attribute = new Attribute();
        apply(attribute, request);
        return AttributeResponse.from(attributeRepository.save(attribute));
    }

    // load -> check the OTHERS -> fill (saved automatically)
    @Transactional
    public AttributeResponse update(Integer id, AttributeRequest request) {
        Attribute attribute = getOrThrow(id);
        if (attributeRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new ConflictException("Name already used: " + request.name());
        }
        apply(attribute, request);
        return AttributeResponse.from(attribute);
    }

    @Transactional
    public void delete(Integer id) {
        Attribute attribute = getOrThrow(id);
        // its values go with it (ON DELETE CASCADE), and would be removed from the SKUs
        if (skuRepository.existsByValuesAttributeId(id)) {
            throw new ConflictException("Attribute used by a product variant: " + attribute.getName());
        }
        attributeRepository.delete(attribute);
    }

    // copies the request into the entity, used by create and update
    private void apply(Attribute attribute, AttributeRequest request) {
        attribute.setName(request.name());
        attribute.setKind(request.kind() == null ? AttributeKind.DROPDOWN : request.kind());
        attribute.setPosition(request.position() == null ? 0 : request.position());
        attribute.setVisible(request.visible() == null || request.visible());
    }

    // finds it, or stops everything with a 404
    private Attribute getOrThrow(Integer id) {
        return attributeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Attribute not found: " + id));
    }
}