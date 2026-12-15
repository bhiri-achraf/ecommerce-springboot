package com.shop.ecommerce.catalog.tag.repository;

import com.shop.ecommerce.catalog.tag.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TagRepository extends JpaRepository<Tag, Integer> {
    List<Tag> findAllByOrderByLabelAsc();
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Integer id);
    boolean existsByLabel(String label);
    boolean existsByLabelAndIdNot(String label, Integer id);
}
