package com.shop.ecommerce.productFeature;

import com.shop.ecommerce.common.BaseEntity;
import com.shop.ecommerce.product.Product;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name="product_feature")
public class ProductFeature extends BaseEntity {
    @ManyToOne(fetch =FetchType.LAZY)
    @JoinColumn(name = "product_id",nullable = false)
    private Product product;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private int position;

    public Product getProduct() {
        return product;
    }
    public void setProduct(Product product) {
        this.product = product;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public int getPosition() {

        return position;
    }
    public void setPosition(int position) {
        this.position = position;
    }
}
