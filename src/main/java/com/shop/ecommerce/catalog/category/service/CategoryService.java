package com.shop.ecommerce.catalog.category.service;

import com.shop.ecommerce.catalog.category.dto.CategoryRequest;
import com.shop.ecommerce.catalog.category.dto.CategoryResponse;
import com.shop.ecommerce.catalog.category.dto.CategoryTreeResponse;
import com.shop.ecommerce.catalog.category.entity.Category;
import com.shop.ecommerce.catalog.category.repository.CategoryRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly=true)
public class CategoryService {
    private final CategoryRepository repository;
    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }
    public List<CategoryResponse> findAll(){
        return  repository.findAllByOrderByPositionAscLabelAsc().stream().map(CategoryResponse::from).toList();
    }
    public CategoryResponse findById(Integer id) {
        return CategoryResponse.from(getOrThrow(id));
    }

    public List<CategoryTreeResponse> tree() {
        Map<Integer, List<Category>> byParent = new HashMap<>();
        for (Category c : repository.findByVisibleTrueOrderByPositionAscLabelAsc()) {
            Integer parentId = c.getParent() == null ? null : c.getParent().getId();
            byParent.computeIfAbsent(parentId, k -> new ArrayList<>()).add(c);
        }
        return childrenOf(null, byParent);
    }
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (repository.existsBySlug(request.slug())) {
            throw new ConflictException("Slug already used: " + request.slug());
        }
        Category category = new Category();
        apply(category, request);
        return CategoryResponse.from(repository.save(category));
    }

    @Transactional
    public CategoryResponse update(Integer id, CategoryRequest request) {
        Category category = getOrThrow(id);
        if (repository.existsBySlugAndIdNot(request.slug(), id)) {
            throw new ConflictException("Slug already used: " + request.slug());
        }
        apply(category, request);
        return CategoryResponse.from(category); // no save(): JPA saves changes at commit
    }

    @Transactional
    public void delete(Integer id) {
        Category category = getOrThrow(id);
        if (repository.existsByParentId(id)) {
            throw new ConflictException("Category has subcategories");
        }
        repository.delete(category);
    }

    private void apply(Category category, CategoryRequest request) {
        category.setParent(resolveParent(request.parentId(), category.getId()));
        category.setLabel(request.label());
        category.setSlug(request.slug());
        category.setPosition(request.position() == null ? 0 : request.position());
        category.setVisible(request.visible() == null || request.visible());
    }

    // Walk up the ancestors so a category can't end up inside itself
    private Category resolveParent(Integer parentId, Integer selfId) {
        if (parentId == null) return null;
        Category parent = getOrThrow(parentId);
        for (Category c = parent; c != null; c = c.getParent()) {
            if (c.getId().equals(selfId)) {
                throw new ConflictException("A category cannot be placed under itself");
            }
        }
        return parent;
    }

    private List<CategoryTreeResponse> childrenOf(Integer parentId, Map<Integer, List<Category>> byParent) {
        return byParent.getOrDefault(parentId, List.of()).stream()
                .map(c -> new CategoryTreeResponse(c.getId(), c.getLabel(), c.getSlug(), childrenOf(c.getId(), byParent)))
                .toList();
    }

    private Category getOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

}
