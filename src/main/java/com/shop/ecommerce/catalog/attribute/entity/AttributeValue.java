package com.shop.ecommerce.catalog.attribute.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "attribute_value")
@Getter
@Setter

@NoArgsConstructor
public class AttributeValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="attribute_id", nullable = false)
    private Attribute attribute;

    @Column(nullable = false)
    private String label;


    private  String colorCode;

    @Column(nullable = false)
    private int position;
}
