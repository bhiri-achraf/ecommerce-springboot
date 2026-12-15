package com.shop.ecommerce.catalog.sku.service;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.attribute.repository.AttributeValueRepository;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.product.repository.ProductRepository;
import com.shop.ecommerce.catalog.sku.dto.PublicSkuResponse;
import com.shop.ecommerce.catalog.sku.dto.SkuRequest;
import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.entity.SkuAvailability;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class SkuService {

    private static final BigDecimal DEFAULT_TVA = BigDecimal.valueOf(19);

    private final SkuRepository skuRepository;
    private final ProductRepository productRepository;
    private final AttributeValueRepository valueRepository;

    public SkuService(SkuRepository skuRepository,
                      ProductRepository productRepository,
                      AttributeValueRepository valueRepository) {
        this.skuRepository = skuRepository;
        this.productRepository = productRepository;
        this.valueRepository = valueRepository;
    }

    public List<SkuResponse> findAll(Integer productId) {
        getProductOrThrow(productId);
        return skuRepository.findByProductIdOrderByCodeAsc(productId)
                .stream()
                .map(SkuResponse::from)
                .toList();
    }

    public SkuResponse findById(Integer productId, Integer id) {
        return SkuResponse.from(getOrThrow(productId, id));
    }

    // customers: only active SKUs, of an active product
    public List<PublicSkuResponse> findPublic(String slug) {
        Product product = productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Product not found: " + slug));
        return skuRepository.findByProductIdAndActiveTrueOrderByPriceHtAscIdAsc(product.getId())
                .stream()
                .map(PublicSkuResponse::from)
                .toList();
    }

    // check the code -> new -> link the product -> fill -> save
    @Transactional
    public SkuResponse create(Integer productId, SkuRequest request) {
        Product product = getProductOrThrow(productId);
        if (skuRepository.existsByCode(request.code())) {
            throw new ConflictException("Code already used: " + request.code());
        }
        Set<AttributeValue> values = getValuesOrThrow(request.valueIds());
        checkCombination(productId, null, values);

        Sku sku = new Sku();
        sku.setProduct(product);
        apply(sku, request, values);
        return SkuResponse.from(skuRepository.save(sku));
    }

    // find it -> check the others -> fill (saved automatically)
    @Transactional
    public SkuResponse update(Integer productId, Integer id, SkuRequest request) {
        Sku sku = getOrThrow(productId, id);
        if (skuRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw new ConflictException("Code already used: " + request.code());
        }
        Set<AttributeValue> values = getValuesOrThrow(request.valueIds());
        checkCombination(productId, id, values);

        apply(sku, request, values);
        return SkuResponse.from(sku);
    }

    // a SKU may already be in an order, so we hide it instead of deleting it
    @Transactional
    public void deactivate(Integer productId, Integer id) {
        getOrThrow(productId, id).setActive(false);
    }

    private void apply(Sku sku, SkuRequest request, Set<AttributeValue> values) {
        sku.setCode(request.code());
        sku.setBarcode(request.barcode());
        sku.setPriceHt(request.priceHt());
        sku.setTvaRate(request.tvaRate() == null ? DEFAULT_TVA : request.tvaRate());
        sku.setDiscountRate(request.discountRate());
        sku.setAllowOrder(request.allowOrder() == null || request.allowOrder());
        sku.setValues(values);
        // not sent: keep the current value
        if (request.active() != null) sku.setActive(request.active());
        sku.setAvailability(availabilityOf(request.availability(), sku.getStockQuantity()));
    }

    // the admin chooses the special ones, the stock decides between IN_STOCK and OUT_OF_STOCK
    private SkuAvailability availabilityOf(SkuAvailability requested, int stock) {
        boolean special = requested != null
                && requested != SkuAvailability.IN_STOCK
                && requested != SkuAvailability.OUT_OF_STOCK;
        if (special) return requested;
        return stock > 0 ? SkuAvailability.IN_STOCK : SkuAvailability.OUT_OF_STOCK;
    }

    // all the ids must exist, with only one value per attribute (not Red and Blue)
    private Set<AttributeValue> getValuesOrThrow(Set<Integer> valueIds) {
        if (valueIds == null) return new HashSet<>();
        Set<AttributeValue> values = new HashSet<>(valueRepository.findAllById(valueIds));
        if (values.size() != valueIds.size()) {
            throw new NotFoundException("One or more attribute values not found: " + valueIds);
        }
        long attributes = values.stream().map(v -> v.getAttribute().getId()).distinct().count();
        if (attributes != values.size()) {
            throw new ConflictException("Choose only one value per attribute");
        }
        return values;
    }

    // a product can't have two SKUs with the same values (two "Red, 42")
    private void checkCombination(Integer productId, Integer currentId, Set<AttributeValue> values) {
        for (Sku other : skuRepository.findByProductIdOrderByCodeAsc(productId)) {
            boolean sameSku = other.getId().equals(currentId);
            if (!sameSku && other.getValues().equals(values)) {
                throw new ConflictException("This combination already exists: " + other.getCode());
            }
        }
    }

    private Product getProductOrThrow(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    // finds the SKU only if it belongs to this product
    private Sku getOrThrow(Integer productId, Integer id) {
        return skuRepository.findByIdAndProductId(id, productId)
                .orElseThrow(() -> new NotFoundException("SKU not found: " + id));
    }
}
