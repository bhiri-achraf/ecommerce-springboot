package com.shop.ecommerce.content.review.entity;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.common.entity.BaseEntity;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.sales.order.entity.OrderItem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "review")
@Getter
@Setter
@NoArgsConstructor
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


}
