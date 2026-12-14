package com.shop.ecommerce.review;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    @GetMapping("/users/{userId}/products/{productId}/review")
    public ReviewResponse findMine(@PathVariable Integer userId, @PathVariable Integer productId) {
        return reviewService.findMine(userId, productId);
    }

    @PostMapping("/users/{userId}/products/{productId}/review")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@PathVariable Integer userId, @PathVariable Integer productId,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(userId, productId, request);
    }

    @PutMapping("/users/{userId}/products/{productId}/review")
    public ReviewResponse update(@PathVariable Integer userId, @PathVariable Integer productId,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviewService.update(userId, productId, request);
    }

    @DeleteMapping("/users/{userId}/products/{productId}/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMine(@PathVariable Integer userId, @PathVariable Integer productId) {
        reviewService.deleteMine(userId, productId);
    }

    // admin
    @GetMapping("/admin/reviews")
    public List<ReviewResponse> findByApproved(@RequestParam(defaultValue = "false") boolean approved) {
        return reviewService.findByApproved(approved);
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
