package com.shop.ecommerce.catalog.product.service;

import com.shop.ecommerce.catalog.product.dto.ProductFeatureRequest;
import com.shop.ecommerce.catalog.product.dto.ProductFeatureResponse;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductFeature;
import com.shop.ecommerce.catalog.product.repository.ProductFeatureRepository;
import com.shop.ecommerce.catalog.product.repository.ProductRepository;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductFeatureService {

    private final ProductFeatureRepository featureRepository;
    private final ProductRepository productRepository;

    public ProductFeatureService(ProductFeatureRepository featureRepository, ProductRepository productRepository) {
        this.featureRepository = featureRepository;
        this.productRepository = productRepository;
    }

    // check the product exists -> list its features
    public List<ProductFeatureResponse> findAll(Integer productId) {
        getProductOrThrow(productId);
        return featureRepository.findByProductIdOrderByPositionAscIdAsc(productId)
                .stream()
                .map(ProductFeatureResponse::from)
                .toList();
    }

    public ProductFeatureResponse findById(Integer productId, Integer id) {
        return ProductFeatureResponse.from(getOrThrow(productId, id));
    }

    // load the product -> new feature -> link it -> fill -> save
    @Transactional
    public ProductFeatureResponse create(Integer productId, ProductFeatureRequest request) {
        Product product = getProductOrThrow(productId);
        ProductFeature feature = new ProductFeature();
        feature.setProduct(product);
        apply(feature, request);
        return ProductFeatureResponse.from(featureRepository.save(feature));
    }

    // load the feature -> fill (saved automatically)
    @Transactional
    public ProductFeatureResponse update(Integer productId, Integer id, ProductFeatureRequest request) {
        ProductFeature feature = getOrThrow(productId, id);
        apply(feature, request);
        return ProductFeatureResponse.from(feature);
    }

    @Transactional
    public void delete(Integer productId, Integer id) {
        featureRepository.delete(getOrThrow(productId, id));
    }

    private void apply(ProductFeature feature, ProductFeatureRequest request) {
        feature.setTitle(request.title());
        feature.setDescription(request.description());
        feature.setPosition(request.position() == null ? 0 : request.position());
    }

    private Product getProductOrThrow(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    // finds the feature only if it belongs to this product
    private ProductFeature getOrThrow(Integer productId, Integer id) {
        return featureRepository.findByIdAndProductId(id, productId)
                .orElseThrow(() -> new NotFoundException("Feature not found: " + id));
    }
}