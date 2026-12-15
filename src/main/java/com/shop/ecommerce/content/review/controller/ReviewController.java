package com.shop.ecommerce.content.review.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.content.review.dto.ProductReviewsResponse;
import com.shop.ecommerce.content.review.dto.ReviewRequest;
import com.shop.ecommerce.content.review.dto.ReviewResponse;
import com.shop.ecommerce.content.review.dto.ReviewStats;
import com.shop.ecommerce.content.review.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // everyone
    @GetMapping("/products/{slug}/reviews")
    public ProductReviewsResponse findPublic(@PathVariable String slug,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return reviewService.findPublic(slug, page, size);
    }

    // customer
    @GetMapping("/me/products/{productId}/review")
    public ReviewResponse findMine(@CurrentUserId Integer userId, @PathVariable Integer productId) {
        return reviewService.findMine(userId, productId);
    }

    @PostMapping("/me/products/{productId}/review")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@CurrentUserId  Integer userId, @PathVariable Integer productId,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(userId, productId, request);
    }

    @PutMapping("/me/products/{productId}/review")
    public ReviewResponse update(@CurrentUserId  Integer userId, @PathVariable Integer productId,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviewService.update(userId, productId, request);
    }

    @DeleteMapping("/me/products/{productId}/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMine(@CurrentUserId  Integer userId, @PathVariable Integer productId) {
        reviewService.deleteMine(userId, productId);
    }

    // admin
    // /admin/reviews?approved=false&rating=1&search=size&page=0&size=10&sort=createdAt,desc
    @GetMapping("/admin/reviews")
    public PageResponse<ReviewResponse> findAdmin(@RequestParam(defaultValue = "false") boolean approved,
                                                  @RequestParam(required = false) Integer rating,
                                                  @RequestParam(defaultValue = "") String search,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) String sort) {
        return reviewService.findAdmin(approved, rating, search, page, size, sort);
    }

    @GetMapping("/admin/reviews/stats")
    public ReviewStats stats() {
        return reviewService.stats();
    }

    @PutMapping("/admin/reviews/{id}/approve")
    public ReviewResponse approve(@PathVariable Integer id) {
        return reviewService.approve(id);
    }

    @DeleteMapping("/admin/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        reviewService.delete(id);
    }
}
