package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReviewTest {

    private Review review;

    @BeforeEach
    void setUp() {
        review = new Review();
    }

    @Test
    @DisplayName("Should verify all Getters and Setters")
    void testGettersAndSetters() {
        Product product = new Product();
        product.setId(101L);
        product.setName("Organic Coffee");

        Customer customer = new Customer();
        customer.setId(55L);
        customer.setCustomerCode("CUST-001");

        LocalDateTime now = LocalDateTime.now();
        String text = "Excellent product, highly recommended!";
        int rating = 5;

        review.setId(1L);
        review.setProduct(product);
        review.setCustomer(customer);
        review.setRating(rating);
        review.setReviewText(text);
        review.setCreatedAt(now);

        assertAll("Review Properties",
                () -> assertEquals(1L, review.getId()),
                () -> assertEquals(product, review.getProduct()),
                () -> assertEquals(customer, review.getCustomer()),
                () -> assertEquals(rating, review.getRating()),
                () -> assertEquals(text, review.getReviewText()),
                () -> assertEquals(now, review.getCreatedAt())
        );
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        Review newReview = new Review();
        assertNotNull(newReview, "JPA requires a non-null instance via default constructor");
    }

    @Test
    @DisplayName("Should handle null relationships gracefully")
    void testNullRelationships() {
        review.setProduct(null);
        review.setCustomer(null);

        assertNull(review.getProduct());
        assertNull(review.getCustomer());
    }

    @Test
    @DisplayName("Should handle boundary ratings")
    void testRatingBoundaries() {
        // Testing that the POJO holds the values (validation usually happens in Service/Controller)
        review.setRating(1);
        assertEquals(1, review.getRating());

        review.setRating(5);
        assertEquals(5, review.getRating());
    }

    @Test
    @DisplayName("Should verify temporal data consistency")
    void testCreatedAt() {
        LocalDateTime pastDate = LocalDateTime.now().minusDays(10);
        review.setCreatedAt(pastDate);

        assertEquals(pastDate, review.getCreatedAt());
        assertTrue(review.getCreatedAt().isBefore(LocalDateTime.now()));
    }
}