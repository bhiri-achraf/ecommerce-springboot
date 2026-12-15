package com.shop.ecommerce.catalog.unit.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "unit")
@Getter
@Setter
@NoArgsConstructor
public class Unit extends BaseEntity {
    @Column(nullable = false,unique = true)
    private String code;

    @Column(nullable = false)
    private String label;

    private Integer minimalQuantity;


}
