package com.shop.ecommerce.sales.order.entity;

import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_item")
public class OrderItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sku_id")
    private Sku sku;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String skuCode;

    private String optionsText;

    private String imageUrl;

    @Column(nullable = false)
    private long unitPriceHt;

    @Column(nullable = false)
    private BigDecimal tvaRate;

    private BigDecimal discountRate;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private long lineTotalTtc;


    public String getSkuCode() {
        return skuCode;
    }
    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }
    public String getOptionsText() {
        return optionsText;
    }
    public void setOptionsText(String optionsText) {
        this.optionsText = optionsText;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public long getUnitPriceHt() {
        return unitPriceHt;
    }
    public void setUnitPriceHt(long unitPriceHt) {
        this.unitPriceHt = unitPriceHt;
    }
    public BigDecimal getTvaRate() {
        return tvaRate;
    }
    public void setTvaRate(BigDecimal tvaRate) {
        this.tvaRate = tvaRate;
    }
    public BigDecimal getDiscountRate() {
        return discountRate;
    }
    public void setDiscountRate(BigDecimal discountRate) {
        this.discountRate = discountRate;
    }
    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public long getLineTotalTtc() {
        return lineTotalTtc;
    }
    public void setLineTotalTtc(long lineTotalTtc) {
        this.lineTotalTtc = lineTotalTtc;
    }
    public Order getOrder() {
        return order;
    }
    public void setOrder(Order order) {
        this.order = order;
    }
    public Sku getSku() {
        return sku;
    }
    public void setSku(Sku sku) {
        this.sku = sku;
    }
    public String getLabel() {
        return label;
    }
    public void setLabel(String label) {
        this.label = label;
    }

}
