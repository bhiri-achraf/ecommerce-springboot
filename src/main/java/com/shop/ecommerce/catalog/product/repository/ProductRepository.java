package com.shop.ecommerce.catalog.product.repository;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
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

    // admin table: every filter is optional (null = all); the stock filter is a min..max of the summed active stock
    @EntityGraph(attributePaths = "category")
    @Query("""
            SELECT p FROM Product p
            WHERE (:status IS NULL OR p.status = :status)
              AND (:categoryId IS NULL OR p.category.id = :categoryId)
              AND (LOWER(p.label) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.slug) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:minStock IS NULL
                   OR (SELECT COALESCE(SUM(s.stockQuantity), 0) FROM Sku s
                       WHERE s.product = p AND s.active = true) BETWEEN :minStock AND :maxStock)
            """)
    Page<Product> adminSearch(String search, ProductStatus status, Integer categoryId,
                              Integer minStock, Integer maxStock, Pageable pageable);

    long countByStatus(ProductStatus status);
}
