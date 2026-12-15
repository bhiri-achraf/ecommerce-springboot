package com.shop.ecommerce.config;

import com.shop.ecommerce.catalog.attribute.entity.Attribute;
import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.attribute.repository.AttributeRepository;
import com.shop.ecommerce.catalog.attribute.repository.AttributeValueRepository;
import com.shop.ecommerce.catalog.category.entity.Category;
import com.shop.ecommerce.catalog.category.repository.CategoryRepository;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.product.repository.ProductRepository;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.entity.SkuAvailability;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.content.media.entity.Media;
import com.shop.ecommerce.content.media.entity.MediaKind;
import com.shop.ecommerce.content.media.repository.MediaRepository;
import com.shop.ecommerce.content.slider.entity.Slider;
import com.shop.ecommerce.content.slider.repository.SliderRepository;
import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;
import com.shop.ecommerce.sales.shipping.repository.ShippingMethodRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Fills an empty shop with demo products from seed/catalog.json (free test data from dummyjson.com).
// Only on with app.dev-catalog=true in .env, and only once: it stops if the "fashion" category exists.
@Component
@ConditionalOnBooleanProperty("app.dev-catalog")
@RequiredArgsConstructor
public class DevCatalogSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevCatalogSeeder.class);
    private static final BigDecimal TVA = new BigDecimal("19.00");

    private final ObjectMapper objectMapper;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final SkuRepository skuRepository;
    private final MediaRepository mediaRepository;
    private final AttributeRepository attributeRepository;
    private final AttributeValueRepository attributeValueRepository;
    private final SliderRepository sliderRepository;
    private final ShippingMethodRepository shippingMethodRepository;

    // the shape of seed/catalog.json
    record SeedCategory(String slug, String label, List<SeedCategory> children) {}
    record SeedSlide(String title, String description, String imageUrl, String linkUrl) {}
    record SeedProduct(String category, String label, String slug, String brand, String summary, String description,
                       String code, String barcode, long priceHt, Integer discount, int stock,
                       String sizeAttribute, List<String> sizes, List<String> images) {}
    record SeedShipping(String label, long price, Long freeAbove) {}
    record SeedFile(List<SeedCategory> categories, List<SeedSlide> slides, List<SeedShipping> shippingMethods,
                    List<SeedProduct> products) {}

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (categoryRepository.existsBySlug("fashion")) {
            return; // already seeded
        }
        SeedFile seed;
        try (InputStream in = new ClassPathResource("seed/catalog.json").getInputStream()) {
            seed = objectMapper.readValue(in, SeedFile.class);
        }

        Map<String, Category> categories = new HashMap<>();
        saveCategories(seed.categories(), null, categories);

        int position = (int) sliderRepository.count();
        for (SeedSlide s : seed.slides()) {
            Slider slider = new Slider();
            slider.setTitle(s.title());
            slider.setDescription(s.description());
            slider.setImageUrl(s.imageUrl());
            slider.setLinkUrl(s.linkUrl());
            slider.setPosition(position++);
            sliderRepository.save(slider);
        }

        // a shop cannot take orders without a delivery method: add them only if there are none
        if (shippingMethodRepository.count() == 0) {
            for (SeedShipping m : seed.shippingMethods()) {
                ShippingMethod method = new ShippingMethod();
                method.setLabel(m.label());
                method.setPrice(m.price());
                method.setFreeAbove(m.freeAbove());
                method.setActive(true);
                shippingMethodRepository.save(method);
            }
        }

        Map<String, AttributeValue> sizeValues = new HashMap<>();
        for (SeedProduct p : seed.products()) {
            saveProduct(p, categories.get(p.category()), sizeValues);
        }
        log.warn("Dev catalog is ON: {} demo products added", seed.products().size());
    }

    private void saveCategories(List<SeedCategory> list, Category parent, Map<String, Category> saved) {
        if (list == null) {
            return;
        }
        int position = 0;
        for (SeedCategory c : list) {
            Category category = new Category();
            category.setParent(parent);
            category.setLabel(c.label());
            category.setSlug(c.slug());
            category.setPosition(position++);
            saved.put(c.slug(), categoryRepository.save(category));
            saveCategories(c.children(), category, saved);
        }
    }

    private void saveProduct(SeedProduct p, Category category, Map<String, AttributeValue> sizeValues) {
        Product product = new Product();
        product.setCategory(category);
        product.setLabel(p.label());
        product.setSlug(p.slug());
        product.setBrand(p.brand());
        product.setSummary(p.summary());
        product.setDescription(p.description());
        product.setStatus(ProductStatus.ACTIVE);
        productRepository.save(product);

        if (p.sizes() == null) {
            saveSku(product, p, p.code(), p.barcode(), p.stock(), null);
        } else {
            // the stock is shared between the sizes
            int each = Math.max(1, p.stock() / p.sizes().size());
            for (String size : p.sizes()) {
                AttributeValue value = sizeValues.computeIfAbsent(p.sizeAttribute() + ":" + size,
                        key -> sizeValue(p.sizeAttribute(), size));
                saveSku(product, p, p.code() + "-" + size, null, each, value);
            }
        }

        int position = 0;
        for (String url : p.images()) {
            Media media = new Media();
            media.setKind(MediaKind.IMAGE);
            media.setUrl(url);
            media.setAlt(p.label());
            media.setPosition(position++);
            media.setProduct(product);
            mediaRepository.save(media);
        }
    }

    private void saveSku(Product product, SeedProduct p, String code, String barcode, int stock, AttributeValue value) {
        Sku sku = new Sku();
        sku.setProduct(product);
        sku.setCode(code);
        sku.setBarcode(barcode);
        sku.setPriceHt(p.priceHt());
        sku.setTvaRate(TVA);
        sku.setDiscountRate(p.discount() == null ? null : BigDecimal.valueOf(p.discount()));
        sku.setStockQuantity(stock);
        sku.setAvailability(stock > 0 ? SkuAvailability.IN_STOCK : SkuAvailability.OUT_OF_STOCK);
        if (value != null) {
            sku.getValues().add(value);
        }
        skuRepository.save(sku);
    }

    // "Size" -> "M", created the first time it is needed
    private AttributeValue sizeValue(String attributeName, String label) {
        Attribute attribute = attributeRepository.findByName(attributeName).orElseGet(() -> {
            Attribute a = new Attribute();
            a.setName(attributeName);
            return attributeRepository.save(a);
        });
        return attributeValueRepository.findByAttributeIdOrderByPositionAscLabelAsc(attribute.getId()).stream()
                .filter(v -> v.getLabel().equals(label)).findFirst()
                .orElseGet(() -> {
                    AttributeValue v = new AttributeValue();
                    v.setAttribute(attribute);
                    v.setLabel(label);
                    v.setPosition(attributeValueRepository.findByAttributeIdOrderByPositionAscLabelAsc(attribute.getId()).size());
                    return attributeValueRepository.save(v);
                });
    }
}
