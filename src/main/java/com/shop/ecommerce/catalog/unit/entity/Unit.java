package com.shop.ecommerce.catalog.unit.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "unit")
public class Unit extends BaseEntity {
    @Column(nullable = false,unique = true)
    private String code;

    @Column(nullable = false)
    private String label;

    private Integer minimalQuantity;

    public  Integer getMinimalQuantity() {
        return minimalQuantity;
    }
    public void setMinimalQuantity(Integer minimalQuantity) {
        this.minimalQuantity = minimalQuantity;
    }
    public String getLabel() {
        return label;
    }
    public void setLabel(String label) {
        this.label = label;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
}
