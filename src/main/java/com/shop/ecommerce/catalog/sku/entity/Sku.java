package com.shop.ecommerce.catalog.sku.entity;

import com.shop.ecommerce.catalog.attribute.entity.AttributeValue;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

// preorder_start, preorder_end and weight_grams exist in the table but are not used yet
// DynamicUpdate: only save the columns that changed, so editing a SKU never overwrites the stock
@Entity
@Table(name = "sku")
@DynamicUpdate
public class Sku extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, unique = true)
    private String code;

    private String barcode;

    // in millimes: 8500 = 8.500 TND
    @Column(nullable = false)
    private long priceHt;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal tvaRate;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(nullable = false)
    private int stockQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkuAvailability availability = SkuAvailability.IN_STOCK;

    @Column(nullable = false)
    private boolean allowOrder = true;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToMany
    @JoinTable(name = "sku_attribute_value",
            joinColumns = @JoinColumn(name = "sku_id"),
            inverseJoinColumns = @JoinColumn(name = "attribute_value_id"))
    private Set<AttributeValue> values = new HashSet<>();

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public long getPriceHt() { return priceHt; }
    public void setPriceHt(long priceHt) { this.priceHt = priceHt; }
    public BigDecimal getTvaRate() { return tvaRate; }
    public void setTvaRate(BigDecimal tvaRate) { this.tvaRate = tvaRate; }
    public BigDecimal getDiscountRate() { return discountRate; }
    public void setDiscountRate(BigDecimal discountRate) { this.discountRate = discountRate; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public SkuAvailability getAvailability() { return availability; }
    public void setAvailability(SkuAvailability availability) { this.availability = availability; }
    public boolean isAllowOrder() { return allowOrder; }
    public void setAllowOrder(boolean allowOrder) { this.allowOrder = allowOrder; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Set<AttributeValue> getValues() { return values; }
    public void setValues(Set<AttributeValue> values) { this.values = values; }
}
