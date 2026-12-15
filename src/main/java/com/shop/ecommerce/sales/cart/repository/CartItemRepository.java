package com.shop.ecommerce.sales.cart.repository;

import com.shop.ecommerce.sales.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    List<CartItem> findByCartIdOrderByIdAsc(Integer cartId);
    List<CartItem> findByCartIdOrderBySkuIdAsc(Integer cartId);
    Optional<CartItem> findByCartIdAndSkuId(Integer cartId, Integer skuId);
}