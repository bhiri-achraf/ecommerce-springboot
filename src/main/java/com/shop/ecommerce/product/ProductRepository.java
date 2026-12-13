package com.shop.ecommerce.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Integer> {
    List<Product> findAllByOrderByLabelAsc();
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Integer  id);
}
