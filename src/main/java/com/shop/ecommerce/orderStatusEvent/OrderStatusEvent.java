package com.shop.ecommerce.orderStatusEvent;


import com.shop.ecommerce.common.BaseEntity;
import com.shop.ecommerce.order.Order;
import com.shop.ecommerce.order.OrderStatus;
import com.shop.ecommerce.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "order_status_event")
public class OrderStatusEvent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    private String note;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    public Order getOrder() {
        return order;
    }
    public void setOrder(Order order) {
        this.order = order;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus(OrderStatus orderStatus) {
        this.status = orderStatus;
    }
    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
    }
    public User getActor() {
        return actor;
    }
    public void setActor(User actor) {
        this.actor = actor;
    }

}
