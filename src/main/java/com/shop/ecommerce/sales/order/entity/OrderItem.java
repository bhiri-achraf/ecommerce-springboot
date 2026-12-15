package com.shop.ecommerce.sales.order.entity;

import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_item")
@Getter
@Setter
@NoArgsConstructor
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




}
