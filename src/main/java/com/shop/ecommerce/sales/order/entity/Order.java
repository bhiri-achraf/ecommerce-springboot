package com.shop.ecommerce.sales.order.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "orders")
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

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public boolean isPreorder() {
        return preorder;
    }

    public void setPreorder(boolean preorder) {
        this.preorder = preorder;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public long getSubtotalHt() {
        return subtotalHt;
    }

    public void setSubtotalHt(long subtotalHt) {
        this.subtotalHt = subtotalHt;
    }

    public long getTvaTotal() {
        return tvaTotal;
    }

    public void setTvaTotal(long tvaTotal) {
        this.tvaTotal = tvaTotal;
    }

    public long getDiscountTotal() {
        return discountTotal;
    }

    public void setDiscountTotal(long discountTotal) {
        this.discountTotal = discountTotal;
    }

    public long getShippingPrice() {
        return shippingPrice;
    }

    public void setShippingPrice(long shippingPrice) {
        this.shippingPrice = shippingPrice;
    }

    public long getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(long grandTotal) {
        this.grandTotal = grandTotal;
    }

    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public String getShipFullName() {
        return shipFullName;
    }

    public void setShipFullName(String shipFullName) {
        this.shipFullName = shipFullName;
    }

    public String getShipPhone() {
        return shipPhone;
    }

    public void setShipPhone(String shipPhone) {
        this.shipPhone = shipPhone;
    }

    public String getShipLine1() {
        return shipLine1;
    }

    public void setShipLine1(String shipLine1) {
        this.shipLine1 = shipLine1;
    }

    public String getShipLine2() {
        return shipLine2;
    }

    public void setShipLine2(String shipLine2) {
        this.shipLine2 = shipLine2;
    }

    public String getShipCity() {
        return shipCity;
    }

    public void setShipCity(String shipCity) {
        this.shipCity = shipCity;
    }

    public String getShipGovernorate() {
        return shipGovernorate;
    }

    public void setShipGovernorate(String shipGovernorate) {
        this.shipGovernorate = shipGovernorate;
    }

    public String getShipZipCode() {
        return shipZipCode;
    }

    public void setShipZipCode(String shipZipCode) {
        this.shipZipCode = shipZipCode;
    }

    public String getShipCountry() {
        return shipCountry;
    }

    public void setShipCountry(String shipCountry) {
        this.shipCountry = shipCountry;
    }

    public Instant getExpectedDelivery() {
        return expectedDelivery;
    }

    public void setExpectedDelivery(Instant expectedDelivery) {
        this.expectedDelivery = expectedDelivery;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}
