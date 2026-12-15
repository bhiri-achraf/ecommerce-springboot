package com.shop.ecommerce.sales.order.repository;

import com.shop.ecommerce.sales.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
    List<OrderItem> findByOrderIdOrderByIdAsc(Integer orderId);

    // did this user receive this product? (newest first)
    @Query("""
            SELECT i FROM OrderItem i
            WHERE i.order.user.id = :userId
              AND i.sku.product.id = :productId
              AND i.order.status = OrderStatus.DELIVERED
            ORDER BY i.id DESC
            """)
    List<OrderItem> findDelivered(Integer userId, Integer productId);
}