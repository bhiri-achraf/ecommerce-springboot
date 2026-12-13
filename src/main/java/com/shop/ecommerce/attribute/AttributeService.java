package com.shop.ecommerce.attribute;

import com.shop.ecommerce.common.ConflictException;
import com.shop.ecommerce.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AttributeService {

    private final AttributeRepository attributeRepository;

    public AttributeService(AttributeRepository attributeRepository) {
        this.attributeRepository = attributeRepository;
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
        attributeRepository.delete(getOrThrow(id));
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