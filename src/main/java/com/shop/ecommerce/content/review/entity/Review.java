package com.shop.ecommerce.content.review.entity;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.common.entity.BaseEntity;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.sales.order.entity.OrderItem;
import jakarta.persistence.*;

@Entity
@Table(name = "review")
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // filled = this customer really received the product ("verified purchase")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;

    // 1 to 5 stars
    @Column(nullable = false)
    private int rating;

    private String title;

    @Column(columnDefinition = "text")
    private String body;

    // customers only see a review after an admin approves it
    @Column(nullable = false)
    private boolean approved;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }

    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}
