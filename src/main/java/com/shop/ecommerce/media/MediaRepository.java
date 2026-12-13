package com.shop.ecommerce.media;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MediaRepository extends JpaRepository<Media, Integer> {
    List<Media> findAllByOrderByPositionAscIdAsc();
    List<Media> findByProductIdOrderByPositionAscIdAsc(Integer productId);
}
