package com.shop.ecommerce.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByApprovedOrderByIdDesc(boolean approved);
    Page<Review> findByProductIdAndApprovedTrueOrderByIdDesc(Integer productId, Pageable pageable);
    Optional<Review> findByProductIdAndUserId(Integer productId, Integer userId);
    boolean existsByProductIdAndUserId(Integer productId, Integer userId);

    // e.g. 4.5; null when there are no reviews
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId AND r.approved = true")
    Double averageRating(Integer productId);
}
