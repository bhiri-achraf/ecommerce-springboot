package com.shop.ecommerce.catalog.product.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name="product_feature")
@Getter
@Setter
@NoArgsConstructor
public class ProductFeature extends BaseEntity {
    @ManyToOne(fetch =FetchType.LAZY)
    @JoinColumn(name = "product_id",nullable = false)
    private Product product;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private int position;


}
