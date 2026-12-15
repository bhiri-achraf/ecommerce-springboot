package com.shop.ecommerce.sales.shipping.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "shipping_method")
public class ShippingMethod  extends BaseEntity {

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private long price;


    private Long freeAbove;

    @Column(nullable = false)
    private boolean active;

    public String getLabel() {
        return label;
    }
    public void setLabel(String label) {
        this.label = label;
    }
    public long getPrice() {
        return price;
    }
    public void setPrice(long price) {
        this.price = price;
    }
    public Long getFreeAbove() {
        return freeAbove;
    }
    public void setFreeAbove(Long freeAbove) {
        this.freeAbove = freeAbove;
    }

    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
}
