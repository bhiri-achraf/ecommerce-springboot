package com.shop.ecommerce.sales.cart.entity;

import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "cart_item")
public class CartItem extends BaseEntity
{
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "sku_id")
    private Sku sku;

    @Column(nullable = false)
    private int quantity;

    public Cart getCart() {
        return cart;
    }
    public void setCart(Cart cart) {
        this.cart = cart;
    }
    public Sku getSku() {
        return sku;
    }
    public void setSku(Sku sku) {
        this.sku = sku;
    }
    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
