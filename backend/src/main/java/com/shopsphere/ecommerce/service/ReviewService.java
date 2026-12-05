
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.ReviewRequest;
import com.shopsphere.ecommerce.dto.response.ProductRatingSummary;
import com.shopsphere.ecommerce.dto.response.ReviewResponse;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.entity.Review;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.repository.OrderRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;
import com.shopsphere.ecommerce.repository.ReviewRepository;
import com.shopsphere.ecommerce.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderRepository orderRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public ReviewResponse createReview(
            Long productId,
            ReviewRequest request,
            String email
    ) {
        Product product = getProduct(productId);
        User user = getUser(email);

        boolean purchased = orderRepository
                .hasCustomerPurchasedProduct(email, productId);

        if (!purchased) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers who purchased and received this product can review it"
            );
        }

        if (reviewRepository.existsByUserIdAndProductId(
                user.getId(), productId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this product"
            );
        }

        Review review = new Review(
                user,
                product,
                request.getRating(),
                request.getComment()
        );

        return toResponse(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getProductReviews(
            Long productId,
            Pageable pageable
    ) {
        getProduct(productId);

        return reviewRepository
                .findByProductIdOrderByCreatedAtDesc(productId, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public ReviewResponse updateReview(
            Long reviewId,
            ReviewRequest request,
            String email
    ) {
        Review review = reviewRepository
                .findByIdAndUserEmail(reviewId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Review not found"
                ));

        review.update(
                request.getRating(),
                request.getComment()
        );

        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(Long reviewId, String email) {
        Review review = reviewRepository
                .findByIdAndUserEmail(reviewId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Review not found"
                ));

        reviewRepository.delete(review);
    }

    @Transactional(readOnly = true)
    public ProductRatingSummary getRatingSummary(Long productId) {
        getProduct(productId);

        BigDecimal averageRating =
                reviewRepository.calculateAverageRating(productId);

        long totalReviews = reviewRepository.countByProductId(productId);

        if (averageRating == null) {
            averageRating = BigDecimal.ZERO;
        } else {
            averageRating = averageRating.setScale(
                    2,
                    RoundingMode.HALF_UP
            );
        }

        return new ProductRatingSummary(
                productId,
                averageRating,
                totalReviews
        );
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getProduct().getName(),
                review.getUser().getEmail(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
