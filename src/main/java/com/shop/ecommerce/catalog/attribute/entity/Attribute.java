package com.shop.ecommerce.catalog.attribute.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "attribute")
@Getter
@Setter
@NoArgsConstructor
public class Attribute extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttributeKind kind =AttributeKind.DROPDOWN;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private boolean visible = true;

}
