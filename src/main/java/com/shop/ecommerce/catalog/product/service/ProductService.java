package com.shop.ecommerce.catalog.product.service;

import com.shop.ecommerce.catalog.category.entity.Category;
import com.shop.ecommerce.catalog.category.repository.CategoryRepository;
import com.shop.ecommerce.catalog.product.dto.ProductCard;
import com.shop.ecommerce.catalog.product.dto.ProductListItem;
import com.shop.ecommerce.catalog.product.dto.ProductRequest;
import com.shop.ecommerce.catalog.product.dto.ProductResponse;
import com.shop.ecommerce.catalog.product.dto.ProductStats;
import com.shop.ecommerce.catalog.product.dto.ShopFacets;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.product.entity.StockLevel;
import com.shop.ecommerce.catalog.product.repository.ProductRepository;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.catalog.tag.entity.Tag;
import com.shop.ecommerce.catalog.tag.repository.TagRepository;
import com.shop.ecommerce.catalog.unit.entity.Unit;
import com.shop.ecommerce.catalog.unit.repository.UnitRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.common.web.Paging;
import com.shop.ecommerce.content.media.entity.Media;
import com.shop.ecommerce.content.media.entity.MediaKind;
import com.shop.ecommerce.content.media.repository.MediaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UnitRepository unitRepository;
    private final TagRepository tagRepository;
    private final SkuRepository skuRepository;
    private final MediaRepository mediaRepository;

    // what the admin table can sort on: name sent by the front -> entity field
    private static final Map<String, String> ADMIN_SORTS = Map.of(
            "label", "label", "category", "category.label", "status", "status", "createdAt", "createdAt");

    public List<ProductResponse> findAll() {
        return productRepository.findAllByOrderByLabelAsc().stream().map(ProductResponse::from).toList();
    }

    // ---- admin table ----

    public PageResponse<ProductListItem> findAdmin(String search, ProductStatus status, Integer categoryId,
                                                   StockLevel stock, int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, ADMIN_SORTS, Sort.by("label"));
        Page<Product> products = productRepository.adminSearch(search.trim(), status, categoryId,
                stock == null ? null : stock.min(), stock == null ? null : stock.max(), pageable);

        // 2 queries for the whole page, not 2 per row
        List<Integer> ids = products.map(Product::getId).getContent();
        Map<Integer, List<Sku>> skus = activeSkus(ids);
        Map<Integer, String> covers = covers(ids);
        return PageResponse.from(products.map(p ->
                ProductListItem.from(p, skus.getOrDefault(p.getId(), List.of()), covers.get(p.getId()))));
    }

    public ProductStats stats() {
        long activeOutOfStock = productRepository.adminSearch("", ProductStatus.ACTIVE, null,
                StockLevel.OUT_OF_STOCK.min(), StockLevel.OUT_OF_STOCK.max(), Pageable.ofSize(1)).getTotalElements();
        return new ProductStats(
                productRepository.count(),
                productRepository.countByStatus(ProductStatus.ACTIVE),
                productRepository.countByStatus(ProductStatus.DRAFT),
                productRepository.countByStatus(ProductStatus.ARCHIVED),
                activeOutOfStock);
    }

    public ProductResponse findById(Integer id) {
        return ProductResponse.from(getOrThrow(id));
    }

    // ---- shop ----

    // the shop grid: category includes its sub-categories; prices are TTC in millimes
    public PageResponse<ProductCard> findShop(String category, String search, List<String> brands,
                                              Long minPrice, Long maxPrice, boolean inStock,
                                              String sort, int page, int size) {
        Set<Integer> categoryIds = categoryWithChildren(category);
        boolean allCategories = categoryIds == null;
        Collection<Integer> catIds = allCategories ? List.of(-1) : categoryIds; // IN () must not be empty
        boolean allBrands = brands == null || brands.isEmpty();
        Collection<String> brandList = allBrands ? List.of("") : brands;
        String text = search == null ? "" : search.trim();
        int pageIndex = Math.max(page, 0);
        int pageSize = Math.clamp(size, 1, 48);

        Page<Product> products = switch (sort == null ? "" : sort) {
            case "price_asc" -> productRepository.shopSearchByPriceAsc(allCategories, catIds, text,
                    allBrands, brandList, minPrice, maxPrice, inStock, PageRequest.of(pageIndex, pageSize));
            case "price_desc" -> productRepository.shopSearchByPriceDesc(allCategories, catIds, text,
                    allBrands, brandList, minPrice, maxPrice, inStock, PageRequest.of(pageIndex, pageSize));
            default -> productRepository.shopSearch(allCategories, catIds, text,
                    allBrands, brandList, minPrice, maxPrice, inStock, PageRequest.of(pageIndex, pageSize,
                            "newest".equals(sort) ? Sort.by(Sort.Direction.DESC, "createdAt", "id") : Sort.by("label", "id")));
        };

        List<Integer> ids = products.map(Product::getId).getContent();
        Map<Integer, List<Sku>> skus = activeSkus(ids);
        Map<Integer, String> covers = covers(ids);
        return PageResponse.from(products.map(p ->
                ProductCard.from(p, skus.getOrDefault(p.getId(), List.of()), covers.get(p.getId()))));
    }

    // brands and price range for the filter panel (they ignore the brand and price filters themselves)
    public ShopFacets facets(String category, String search) {
        Set<Integer> categoryIds = categoryWithChildren(category);
        boolean allCategories = categoryIds == null;
        Collection<Integer> catIds = allCategories ? List.of(-1) : categoryIds;
        String text = search == null ? "" : search.trim();
        List<BigDecimal[]> range = productRepository.shopPriceRange(allCategories, catIds, text);
        BigDecimal[] minMax = range.isEmpty() ? new BigDecimal[2] : range.getFirst();
        return new ShopFacets(productRepository.shopBrands(allCategories, catIds, text),
                toMillimes(minMax[0]), toMillimes(minMax[1]));
    }

    // the category with this slug and all the categories under it, or null for "all categories"
    private Set<Integer> categoryWithChildren(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        List<Category> all = categoryRepository.findByVisibleTrueOrderByPositionAscLabelAsc();
        Category root = all.stream().filter(c -> c.getSlug().equals(slug)).findFirst()
                .orElseThrow(() -> new NotFoundException("Category not found: " + slug));
        Set<Integer> ids = new HashSet<>(List.of(root.getId()));
        boolean added = true;
        while (added) { // one more level each turn, until nothing new is found
            added = false;
            for (Category c : all) {
                if (c.getParent() != null && ids.contains(c.getParent().getId()) && ids.add(c.getId())) {
                    added = true;
                }
            }
        }
        return ids;
    }

    private static Long toMillimes(BigDecimal value) {
        return value == null ? null : value.setScale(0, java.math.RoundingMode.HALF_UP).longValue();
    }

    // the active SKUs of these products, by product id
    private Map<Integer, List<Sku>> activeSkus(List<Integer> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }
        return skuRepository.findByProductIdInAndActiveTrueOrderByCodeAsc(productIds).stream()
                .collect(Collectors.groupingBy(s -> s.getProduct().getId()));
    }

    // the first image of each product, by product id
    private Map<Integer, String> covers(List<Integer> productIds) {
        Map<Integer, String> covers = new HashMap<>();
        if (!productIds.isEmpty()) {
            for (Media m : mediaRepository.findByProductIdInAndKindOrderByPositionAscIdAsc(productIds, MediaKind.IMAGE)) {
                covers.putIfAbsent(m.getProduct().getId(), m.getUrl());
            }
        }
        return covers;
    }

    public ProductResponse findPublicBySlug(String slug) {
        return productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("Product not found: " + slug));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Slug already used: " + request.slug());
        }
        Product product = new Product();
        apply(product, request);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Integer id, ProductRequest request) {
        Product product = getOrThrow(id);
        if (productRepository.existsBySlugAndIdNot(request.slug(), id)) {
            throw new ConflictException("Slug already used: " + request.slug());
        }
        apply(product, request);
        return ProductResponse.from(product);
    }

    // never deleted from the table: only hidden
    @Transactional
    public void archive(Integer id) {
        getOrThrow(id).setStatus(ProductStatus.ARCHIVED);
    }

    private void apply(Product product, ProductRequest request) {
        product.setCategory(getCategoryOrThrow(request.categoryId()));
        product.setUnit(getUnitOrNull(request.unitId()));
        product.setSaleUnit(getUnitOrNull(request.saleUnitId()));
        product.setTags(getTagsOrThrow(request.tagIds()));
        product.setLabel(request.label());
        product.setSlug(request.slug());
        product.setSummary(request.summary());
        product.setDescription(request.description());
        product.setBrand(request.brand());
        product.setMinOrderQty(request.minOrderQty() == null ? 1 : request.minOrderQty());
        // no status sent: keep the current one (DRAFT for a new product)
        if (request.status() != null) {
            product.setStatus(request.status());
        }
    }

    private Product getOrThrow(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    private Category getCategoryOrThrow(Integer categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found: " + categoryId));
    }

    // no id sent: no unit. Wrong id sent: 404
    private Unit getUnitOrNull(Integer unitId) {
        if (unitId == null) return null;
        return unitRepository.findById(unitId)
                .orElseThrow(() -> new NotFoundException("Unit not found: " + unitId));
    }

    // no ids sent: no tags. One wrong id: 404
    private Set<Tag> getTagsOrThrow(Set<Integer> tagIds) {
        if (tagIds == null) return new HashSet<>();
        Set<Tag> tags = new HashSet<>(tagRepository.findAllById(tagIds));
        if (tags.size() != tagIds.size()) {
            throw new NotFoundException("One or more tags not found: " + tagIds);
        }
        return tags;
    }
}
