package com.shop.ecommerce.content.media.entity;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.category.entity.Category;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// belongs to exactly one of: product, attributeValue, category
@Entity
@Table(name = "media")
@Getter
@Setter
@NoArgsConstructor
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


}
