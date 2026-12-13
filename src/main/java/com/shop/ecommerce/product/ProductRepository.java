package com.shop.ecommerce.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Integer> {
    List<Product> findAllByOrderByLabelAsc();
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Integer  id);
    Optional<Product> findBySlugAndStatus(String slug, ProductStatus status);

    @Query("""
            SELECT p FROM Product p
            WHERE p.status = :status
              AND (:categoryId IS NULL OR p.category.id = :categoryId)
              AND LOWER(p.label) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Product> search(ProductStatus status, Integer categoryId, String search, Pageable pageable);
}
