package com.shop.ecommerce.content.media.entity;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.category.entity.Category;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

// belongs to exactly one of: product, attributeValue, category
@Entity
@Table(name = "media")
public class Media extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaKind kind = MediaKind.IMAGE;

    @Column(nullable = false)
    private String url;

    private String alt;

    @Column(nullable = false)
    private int position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_value_id")
    private AttributeValue attributeValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    public MediaKind getKind() { return kind; }
    public void setKind(MediaKind kind) { this.kind = kind; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public AttributeValue getAttributeValue() { return attributeValue; }
    public void setAttributeValue(AttributeValue attributeValue) { this.attributeValue = attributeValue; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
