package com.shop.ecommerce.catalog.category.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="category")
@Getter
@Setter
@NoArgsConstructor
public class Category extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="parent_id")
    private Category parent;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false,unique = true)
    private String slug;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private  boolean visible=true;

}
