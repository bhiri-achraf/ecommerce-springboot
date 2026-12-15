package com.shop.ecommerce.sales.order.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order extends BaseEntity {

    @Column(nullable = false,unique = true)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "is_preorder", nullable = false)
    private boolean preorder;

private String couponCode;

    @Column(nullable = false)
    private long subtotalHt;

    @Column(nullable = false)
    private long tvaTotal;

    @Column(nullable = false)
    private long discountTotal;

@Column(nullable = false)
private long shippingPrice;

    @Column(nullable = false)
    private long grandTotal;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_method_id")
    private ShippingMethod shippingMethod;

@Column(nullable = false)
    private String shipFullName;

    @Column(nullable = false)
    private String shipPhone;

    @Column(nullable = false)
    private String shipLine1;

private String shipLine2;

@Column(nullable = false)
private String shipCity;
    @Column(nullable = false)
    private String shipGovernorate;

    @Column(nullable = false)
    private String shipZipCode;

    @Column(nullable = false)
    private String shipCountry;

private Instant  expectedDelivery;
    private Instant  deliveredAt;


}
