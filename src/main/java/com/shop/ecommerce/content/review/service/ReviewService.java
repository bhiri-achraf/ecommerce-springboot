package com.shop.ecommerce.content.review.service;

import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.product.repository.ProductRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.common.web.Paging;
import com.shop.ecommerce.content.review.dto.ProductReviewsResponse;
import com.shop.ecommerce.content.review.dto.ReviewRequest;
import com.shop.ecommerce.content.review.dto.ReviewResponse;
import com.shop.ecommerce.content.review.dto.ReviewStats;
import com.shop.ecommerce.content.review.entity.Review;
import com.shop.ecommerce.content.review.repository.ReviewRepository;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import com.shop.ecommerce.sales.order.repository.OrderItemRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ProductRepository productRepository,
                         UserRepository userRepository,
                         OrderItemRepository orderItemRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // ---- everyone: the product page ----

    public ProductReviewsResponse findPublic(String slug, int page, int size) {
        Product product = productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Product not found: " + slug));
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50));
        return new ProductReviewsResponse(
                reviewRepository.averageRating(product.getId()),
                PageResponse.from(reviewRepository
                        .findByProductIdAndApprovedTrueOrderByIdDesc(product.getId(), pageable)
                        .map(ReviewResponse::from))
        );
    }

    // ---- customer: my review of this product ----

    public ReviewResponse findMine(Integer userId, Integer productId) {
        return ReviewResponse.from(getMineOrThrow(userId, productId));
    }

    @Transactional
    public ReviewResponse create(Integer userId, Integer productId, ReviewRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        Product product = productRepository.findById(productId)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
        if (reviewRepository.existsByProductIdAndUserId(productId, userId)) {
            throw new ConflictException("You have already reviewed this product");
        }
        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        // "verified purchase" if they received it
        orderItemRepository.findDelivered(userId, productId)
                .stream().findFirst().ifPresent(review::setOrderItem);
        apply(review, request);
        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponse update(Integer userId, Integer productId, ReviewRequest request) {
        Review review = getMineOrThrow(userId, productId);
        apply(review, request);
        return ReviewResponse.from(review);
    }

    @Transactional
    public void deleteMine(Integer userId, Integer productId) {
        reviewRepository.delete(getMineOrThrow(userId, productId));
    }

    // ---- admin ----

    public List<ReviewResponse> findByApproved(boolean approved) {
        return reviewRepository.findByApprovedOrderByIdDesc(approved)
                .stream().map(ReviewResponse::from).toList();
    }

    private static final Map<String, String> ADMIN_SORTS = Map.of(
            "createdAt", "createdAt", "rating", "rating");

    public PageResponse<ReviewResponse> findAdmin(boolean approved, Integer rating, String search,
                                                  int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, ADMIN_SORTS, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(
                reviewRepository.adminSearch(approved, rating, search.trim(), pageable).map(ReviewResponse::from));
    }

    public ReviewStats stats() {
        return new ReviewStats(
                reviewRepository.countByApproved(false),
                reviewRepository.countByApproved(true),
                reviewRepository.averageApprovedRating(),
                reviewRepository.countByOrderItemIsNotNull());
    }

    @Transactional
    public ReviewResponse approve(Integer id) {
        Review review = getOrThrow(id);
        review.setApproved(true);
        return ReviewResponse.from(review);
    }

    @Transactional
    public void delete(Integer id) {
        reviewRepository.delete(getOrThrow(id));
    }

    // ---- helpers ----

    private void apply(Review review, ReviewRequest request) {
        review.setRating(request.rating());
        review.setTitle(request.title());
        review.setBody(request.body());
        // the text changed, so an admin must read it again
        review.setApproved(false);
    }

    private Review getMineOrThrow(Integer userId, Integer productId) {
        return reviewRepository.findByProductIdAndUserId(productId, userId)
                .orElseThrow(() -> new NotFoundException("No review for product: " + productId));
    }

    private Review getOrThrow(Integer id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review not found: " + id));
    }
}
