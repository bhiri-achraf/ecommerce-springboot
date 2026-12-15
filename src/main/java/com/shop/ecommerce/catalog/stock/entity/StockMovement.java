package com.shop.ecommerce.catalog.stock.entity;

import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.common.entity.BaseEntity;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.sales.order.entity.Order;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// one line for each change of the stock: never edited, never deleted
@Entity
@Table(name = "stock_movement")
@Getter
@Setter
@NoArgsConstructor
public class StockMovement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sku_id", nullable = false)
    private Sku sku;

    // +10 = ten pieces came in, -2 = two pieces went out
    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockMovementReason reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    // the admin who did it: filled when auth exists
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    private String note;


}
