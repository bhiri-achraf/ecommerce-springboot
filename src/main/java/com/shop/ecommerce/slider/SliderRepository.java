package com.shop.ecommerce.slider;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SliderRepository extends JpaRepository<Slider, Integer> {
    List<Slider> findAllByOrderByPositionAsc();
    List<Slider> findByVisibleTrueOrderByPositionAscIdAsc();

}
