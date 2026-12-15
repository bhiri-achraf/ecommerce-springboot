package com.shop.ecommerce.catalog.product.service;

import com.shop.ecommerce.catalog.category.entity.Category;
import com.shop.ecommerce.catalog.category.repository.CategoryRepository;
import com.shop.ecommerce.catalog.product.dto.ProductListItem;
import com.shop.ecommerce.catalog.product.dto.ProductRequest;
import com.shop.ecommerce.catalog.product.dto.ProductResponse;
import com.shop.ecommerce.catalog.product.dto.ProductStats;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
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

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          UnitRepository unitRepository,
                          TagRepository tagRepository,
                          SkuRepository skuRepository,
                          MediaRepository mediaRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.unitRepository = unitRepository;
        this.tagRepository = tagRepository;
        this.skuRepository = skuRepository;
        this.mediaRepository = mediaRepository;
    }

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
        Map<Integer, List<Sku>> skus = new HashMap<>();
        Map<Integer, String> covers = new HashMap<>();
        if (!ids.isEmpty()) {
            skus = skuRepository.findByProductIdInAndActiveTrueOrderByCodeAsc(ids).stream()
                    .collect(Collectors.groupingBy(s -> s.getProduct().getId()));
            for (Media m : mediaRepository.findByProductIdInAndKindOrderByPositionAscIdAsc(ids, MediaKind.IMAGE)) {
                covers.putIfAbsent(m.getProduct().getId(), m.getUrl()); // the first one is the cover
            }
        }
        Map<Integer, List<Sku>> skusById = skus;
        return PageResponse.from(products.map(p ->
                ProductListItem.from(p, skusById.getOrDefault(p.getId(), List.of()), covers.get(p.getId()))));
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

    public PageResponse<ProductResponse> findPublic(Integer categoryId, String search, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50), Sort.by("label", "id"));
        return PageResponse.from(
                productRepository.search(ProductStatus.ACTIVE, categoryId, search, pageable).map(ProductResponse::from)
        );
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
