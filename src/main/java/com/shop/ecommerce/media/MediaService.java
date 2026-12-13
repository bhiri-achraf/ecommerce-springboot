package com.shop.ecommerce.media;

import com.shop.ecommerce.attributeValue.AttributeValue;
import com.shop.ecommerce.attributeValue.AttributeValueRepository;
import com.shop.ecommerce.category.Category;
import com.shop.ecommerce.category.CategoryRepository;
import com.shop.ecommerce.common.NotFoundException;
import com.shop.ecommerce.product.Product;
import com.shop.ecommerce.product.ProductRepository;
import com.shop.ecommerce.product.ProductStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MediaService {

    private final MediaRepository mediaRepository;
    private final ProductRepository productRepository;
    private final AttributeValueRepository valueRepository;
    private final CategoryRepository categoryRepository;

    public MediaService(MediaRepository mediaRepository,
                        ProductRepository productRepository,
                        AttributeValueRepository valueRepository,
                        CategoryRepository categoryRepository) {
        this.mediaRepository = mediaRepository;
        this.productRepository = productRepository;
        this.valueRepository = valueRepository;
        this.categoryRepository = categoryRepository;
    }

    // admin: all the media, or only those of one product
    public List<MediaResponse> findAll(Integer productId) {
        List<Media> media = productId == null
                ? mediaRepository.findAllByOrderByPositionAscIdAsc()
                : mediaRepository.findByProductIdOrderByPositionAscIdAsc(productId);
        return media.stream().map(MediaResponse::from).toList();
    }

    // customers: the photos of an active product
    public List<MediaResponse> findPublic(String slug) {
        Product product = productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Product not found: " + slug));
        return findAll(product.getId());
    }

    public MediaResponse findById(Integer id) {
        return MediaResponse.from(getOrThrow(id));
    }

    // new -> fill -> save
    @Transactional
    public MediaResponse create(MediaRequest request) {
        Media media = new Media();
        apply(media, request);
        return MediaResponse.from(mediaRepository.save(media));
    }

    // find it -> fill (saved automatically)
    @Transactional
    public MediaResponse update(Integer id, MediaRequest request) {
        Media media = getOrThrow(id);
        apply(media, request);
        return MediaResponse.from(media);
    }

    @Transactional
    public void delete(Integer id) {
        mediaRepository.delete(getOrThrow(id));
    }

    private void apply(Media media, MediaRequest request) {
        media.setKind(request.kind() == null ? MediaKind.IMAGE : request.kind());
        media.setUrl(request.url());
        media.setAlt(request.alt());
        media.setPosition(request.position() == null ? 0 : request.position());
        // the request has exactly one owner id, so two of these are null
        media.setProduct(getProductOrNull(request.productId()));
        media.setAttributeValue(getValueOrNull(request.attributeValueId()));
        media.setCategory(getCategoryOrNull(request.categoryId()));
    }

    // no id sent: null. Wrong id sent: 404
    private Product getProductOrNull(Integer id) {
        if (id == null) return null;
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    private AttributeValue getValueOrNull(Integer id) {
        if (id == null) return null;
        return valueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Attribute value not found: " + id));
    }

    private Category getCategoryOrNull(Integer id) {
        if (id == null) return null;
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

    private Media getOrThrow(Integer id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found: " + id));
    }
}
