
package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.ReviewRequest;
import com.shopsphere.ecommerce.dto.response.ProductRatingSummary;
import com.shopsphere.ecommerce.dto.response.ReviewResponse;
import com.shopsphere.ecommerce.service.ReviewService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/products/{productId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable Long productId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.createReview(
                productId,
                request,
                authentication.getName()
        );
    }

    @GetMapping("/products/{productId}/reviews")
    public Page<ReviewResponse> getProductReviews(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size);

        return reviewService.getProductReviews(
                productId,
                pageable
        );
    }

    @GetMapping("/products/{productId}/rating")
    public ProductRatingSummary getRatingSummary(
            @PathVariable Long productId
    ) {
        return reviewService.getRatingSummary(productId);
    }

    @PutMapping("/reviews/{reviewId}")
    public ReviewResponse updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.updateReview(
                reviewId,
                request,
                authentication.getName()
        );
    }

    @DeleteMapping("/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication
    ) {
        reviewService.deleteReview(
                reviewId,
                authentication.getName()
        );
    }

    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }
    }
}
