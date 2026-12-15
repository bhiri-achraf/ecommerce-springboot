package com.shop.ecommerce.content.review.repository;

import com.shop.ecommerce.content.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByApprovedOrderByIdDesc(boolean approved);

    // admin table: the reviews to check (approved = false) or the approved ones
    @Query("""
            SELECT r FROM Review r JOIN r.product p JOIN r.user u
            WHERE r.approved = :approved
              AND (:rating IS NULL OR r.rating = :rating)
              AND (LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.label) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(r.title, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(r.body, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Review> adminSearch(boolean approved, Integer rating, String search, Pageable pageable);

    long countByApproved(boolean approved);
    long countByOrderItemIsNotNull();

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.approved = true")
    Double averageApprovedRating();
    Page<Review> findByProductIdAndApprovedTrueOrderByIdDesc(Integer productId, Pageable pageable);
    Optional<Review> findByProductIdAndUserId(Integer productId, Integer userId);
    boolean existsByProductIdAndUserId(Integer productId, Integer userId);

    // e.g. 4.5; null when there are no reviews
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId AND r.approved = true")
    Double averageRating(Integer productId);
}
