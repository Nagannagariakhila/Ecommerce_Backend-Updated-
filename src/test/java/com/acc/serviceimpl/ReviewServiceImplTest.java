package com.acc.serviceimpl;

import com.acc.entity.Customer;
import com.acc.entity.Product;
import com.acc.entity.Review;
import com.acc.exception.ForbiddenException;
import com.acc.repository.CustomerRepository;
import com.acc.repository.ProductRepository;
import com.acc.repository.ReviewRepository;
import com.acc.util.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private ProductRepository productRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private SecurityUtils securityUtils;
    @Mock private ReviewServiceImpl self; // Mock the proxy self-injection

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Product sampleProduct;
    private Customer sampleCustomer;
    private Review sampleReview;

    @BeforeEach
    void setUp() {
        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setAverageRating(0.0);

        sampleCustomer = new Customer();
        sampleCustomer.setId(100L);

        sampleReview = new Review();
        sampleReview.setId(500L);
        sampleReview.setRating(5);
    }

    @Test
    @DisplayName("Should submit review successfully and trigger rating update via proxy")
    void submitReview_Success() {
        // Arrange
        when(securityUtils.getAuthenticatedCustomerId()).thenReturn(100L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(customerRepository.findById(100L)).thenReturn(Optional.of(sampleCustomer));
        when(reviewRepository.save(any(Review.class))).thenReturn(sampleReview);

        // Act
        Review result = reviewService.submitReview(1L, 100L, 5, "Great product!");

        // Assert
        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(reviewRepository).save(any(Review.class));

        // Verify proxy call to ensure @Transactional logic is triggered
        verify(self).updateProductAverageRating(1L);
    }

    @Test
    @DisplayName("Should throw ForbiddenException when customerId does not match authenticated user")
    void submitReview_Forbidden() {
        when(securityUtils.getAuthenticatedCustomerId()).thenReturn(999L); // Different user

        assertThrows(ForbiddenException.class, () ->
                reviewService.submitReview(1L, 100L, 5, "Hack attempt")
        );

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when product does not exist")
    void submitReview_ProductNotFound() {
        when(securityUtils.getAuthenticatedCustomerId()).thenReturn(100L);
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                reviewService.submitReview(1L, 100L, 5, "Review")
        );
    }

    @Test
    @DisplayName("Should correctly calculate and update product average rating")
    void updateProductAverageRating_Calculation() {
        // Arrange
        Review r1 = new Review(); r1.setRating(4);
        Review r2 = new Review(); r2.setRating(5);

        when(reviewRepository.findByProductId(1L)).thenReturn(List.of(r1, r2));
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        // Act
        reviewService.updateProductAverageRating(1L);

        // Assert
        assertEquals(4.5, sampleProduct.getAverageRating());
        verify(productRepository).save(sampleProduct);
    }

    @Test
    @DisplayName("Should set average rating to 0 when no reviews exist")
    void updateProductAverageRating_EmptyReviews() {
        when(reviewRepository.findByProductId(1L)).thenReturn(Collections.emptyList());
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        reviewService.updateProductAverageRating(1L);

        assertEquals(0.0, sampleProduct.getAverageRating());
        verify(productRepository).save(sampleProduct);
    }

    @Test
    @DisplayName("Should fetch reviews by product ID")
    void getReviewsByProductId_Success() {
        when(reviewRepository.findByProductId(1L)).thenReturn(List.of(sampleReview));

        List<Review> result = reviewService.getReviewsByProductId(1L);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }
}