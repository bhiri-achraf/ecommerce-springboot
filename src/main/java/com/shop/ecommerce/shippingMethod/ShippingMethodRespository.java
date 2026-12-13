package com.shop.ecommerce.shippingMethod;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShippingMethodRespository extends JpaRepository<ShippingMethod, Integer> {
    List<ShippingMethod> findAllByOrderByPriceAscIdAsc();
    List<ShippingMethod> findByActiveTrueOrderByPriceAscIdAsc();
}
