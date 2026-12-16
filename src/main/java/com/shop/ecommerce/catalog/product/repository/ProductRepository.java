package com.shop.ecommerce.catalog.product.repository;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.dto.ShopFacets;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Collection;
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

    // ---- shop grid ----

    // price paid by the customer, in millimes: HT, minus the discount, plus the TVA (same as SkuResponse.priceTtc)
    String TTC = "(s.priceHt * (100 - COALESCE(s.discountRate, 0)) * (100 + s.tvaRate) / 10000)";

    // the same, for the SKU joined as j by the price sorts
    String TTC_J = "(j.priceHt * (100 - COALESCE(j.discountRate, 0)) * (100 + j.tvaRate) / 10000)";

    // active products in the chosen categories that match the search; the facets use only this part
    String SHOP_BASE = """
            p.status = com.shop.ecommerce.catalog.product.entity.ProductStatus.ACTIVE
              AND (:allCategories = true OR p.category.id IN :categoryIds)
              AND (LOWER(p.label) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """;

    // ... plus brand, price and stock: a product matches when one of its active SKUs matches
    String SHOP_FILTER = SHOP_BASE + """
              AND (:allBrands = true OR p.brand IN :brands)
              AND EXISTS (SELECT 1 FROM Sku s WHERE s.product = p AND s.active = true
                          AND (:minPrice IS NULL OR """ + TTC + """
             >= :minPrice)
                          AND (:maxPrice IS NULL OR """ + TTC + """
             <= :maxPrice)
                          AND (:inStock = false OR s.stockQuantity > 0))
            """;

    // sorted by the Pageable (name or newest)
    @Query(value = "SELECT p FROM Product p WHERE " + SHOP_FILTER,
            countQuery = "SELECT COUNT(p) FROM Product p WHERE " + SHOP_FILTER)
    Page<Product> shopSearch(boolean allCategories, Collection<Integer> categoryIds, String search,
                             boolean allBrands, Collection<String> brands, Long minPrice, Long maxPrice,
                             boolean inStock, Pageable pageable);

    // sorted by the cheapest active SKU
    @Query(value = "SELECT p FROM Product p JOIN Sku j ON j.product = p AND j.active = true WHERE "
            + SHOP_FILTER + " GROUP BY p ORDER BY MIN" + TTC_J + " ASC, p.id",
            countQuery = "SELECT COUNT(p) FROM Product p WHERE " + SHOP_FILTER)
    Page<Product> shopSearchByPriceAsc(boolean allCategories, Collection<Integer> categoryIds, String search,
                                       boolean allBrands, Collection<String> brands, Long minPrice, Long maxPrice,
                                       boolean inStock, Pageable pageable);

    @Query(value = "SELECT p FROM Product p JOIN Sku j ON j.product = p AND j.active = true WHERE "
            + SHOP_FILTER + " GROUP BY p ORDER BY MIN" + TTC_J + " DESC, p.id",
            countQuery = "SELECT COUNT(p) FROM Product p WHERE " + SHOP_FILTER)
    Page<Product> shopSearchByPriceDesc(boolean allCategories, Collection<Integer> categoryIds, String search,
                                        boolean allBrands, Collection<String> brands, Long minPrice, Long maxPrice,
                                        boolean inStock, Pageable pageable);

    @Query("SELECT new com.shop.ecommerce.catalog.product.dto.ShopFacets$BrandCount(p.brand, COUNT(p)) "
            + "FROM Product p WHERE p.brand IS NOT NULL AND " + SHOP_BASE + " GROUP BY p.brand ORDER BY p.brand")
    List<ShopFacets.BrandCount> shopBrands(boolean allCategories, Collection<Integer> categoryIds, String search);

    // [min, max] TTC price over the active SKUs
    @Query("SELECT MIN" + TTC + ", MAX" + TTC + " FROM Sku s JOIN s.product p WHERE s.active = true AND " + SHOP_BASE)
    List<BigDecimal[]> shopPriceRange(boolean allCategories, Collection<Integer> categoryIds, String search);
}
