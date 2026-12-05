
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.ReviewRequest;
import com.shopsphere.ecommerce.entity.Category;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.repository.OrderRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;
import com.shopsphere.ecommerce.repository.ReviewRepository;
import com.shopsphere.ecommerce.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createReviewShouldRejectCustomerWhoHasNotPurchasedProduct() {
        Product product = new Product(
                "Keyboard",
                "KEY-001",
                "Mechanical keyboard",
                new BigDecimal("79.99"),
                15,
                new Category("Accessories", "Computer accessories")
        );

        User user = new User();
        user.setEmail("customer@example.com");

        ReviewRequest request = new ReviewRequest();

        request.setRating(5);
        request.setComment("Excellent product");

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.hasCustomerPurchasedProduct(
                "customer@example.com",
                10L
        )).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reviewService.createReview(
                        10L,
                        request,
                        "customer@example.com"
                )
        );

        assertEquals(403, exception.getStatusCode().value());

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void createReviewShouldRejectUnknownProduct() {
        ReviewRequest request = new ReviewRequest();

        request.setRating(5);
        request.setComment("Excellent product");

        when(productRepository.findById(404L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reviewService.createReview(
                        404L,
                        request,
                        "customer@example.com"
                )
        );

        verifyNoInteractions(
                userRepository,
                orderRepository,
                reviewRepository
        );
    }

    @Test
    void deleteReviewShouldRejectReviewNotOwnedByCustomer() {
        when(reviewRepository.findByIdAndUserEmail(
                55L,
                "customer@example.com"
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reviewService.deleteReview(
                        55L,
                        "customer@example.com"
                )
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(reviewRepository, never()).delete(any());
    }
}
