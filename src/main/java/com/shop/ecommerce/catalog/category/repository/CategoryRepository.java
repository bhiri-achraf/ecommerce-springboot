package com.shop.ecommerce.catalog.category.repository;

import com.shop.ecommerce.catalog.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category>findAllByOrderByPositionAscLabelAsc();
    List<Category> findByVisibleTrueOrderByPositionAscLabelAsc();
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Integer id);
    boolean existsByParentId(Integer parentId);
}
