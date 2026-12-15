package com.shop.ecommerce.sales.shipping.repository;

import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShippingMethodRepository extends JpaRepository<ShippingMethod, Integer> {
    List<ShippingMethod> findAllByOrderByPriceAscIdAsc();
    List<ShippingMethod> findByActiveTrueOrderByPriceAscIdAsc();
}
