package com.shop.ecommerce.sales.shipping.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "shipping_method")
@Getter
@Setter
@NoArgsConstructor
public class ShippingMethod  extends BaseEntity {

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private long price;


    private Long freeAbove;

    @Column(nullable = false)
    private boolean active;


}
