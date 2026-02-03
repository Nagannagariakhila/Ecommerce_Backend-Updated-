package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.entity.Review;
import com.acc.service.ReviewService;
import com.acc.util.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@Import(GlobalExceptionHandler.class)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private SecurityUtils securityUtils;

    @MockBean
    private JwtUtil jwtUtil; // Required for security filter stability

    @Autowired
    private ObjectMapper objectMapper;

    private Review mockReview;
    private static final Long TEST_PRODUCT_ID = 101L;
    private static final Long TEST_CUSTOMER_ID = 500L;

    @BeforeEach
    void setUp() {
        mockReview = new Review();
        mockReview.setId(1L);
        mockReview.setReviewText("Great product!");
        mockReview.setRating(5);
    }

    @Test
    @DisplayName("POST /api/reviews - Returns 400 with helpful message")
    @WithMockUser
    void handleBasePost_ReturnsError() throws Exception {
        mockMvc.perform(post("/api/reviews")
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Product ID is required")));
    }

    @Test
    @DisplayName("POST /products/{id} - Success (201)")
    @WithMockUser(authorities = "ROLE_CUSTOMER")
    void submitReview_Success() throws Exception {
        // Mock SecurityUtils to return our test customer ID
        when(securityUtils.getAuthenticatedCustomerId()).thenReturn(TEST_CUSTOMER_ID);

        // Mock service call
        when(reviewService.submitReview(eq(TEST_PRODUCT_ID), eq(TEST_CUSTOMER_ID), anyInt(), anyString()))
                .thenReturn(mockReview);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("rating", 5);
        requestBody.put("reviewText", "Awesome!");

        mockMvc.perform(post("/api/reviews/products/{productId}", TEST_PRODUCT_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewText").value("Great product!"));
    }

    @Test
    @DisplayName("POST /products/{id} - Invalid Body (400)")
    @WithMockUser(authorities = "ROLE_ADMIN")
    void submitReview_InvalidBody() throws Exception {
        Map<String, Object> invalidBody = new HashMap<>();
        invalidBody.put("rating", "not-a-number"); // Logic check for instanceOf Number

        mockMvc.perform(post("/api/reviews/products/{productId}", TEST_PRODUCT_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBody)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /products/{id} - Success (200)")
    @WithMockUser
    void getReviewsByProduct_Success() throws Exception {
        when(reviewService.getReviewsByProductId(TEST_PRODUCT_ID))
                .thenReturn(Collections.singletonList(mockReview));

        mockMvc.perform(get("/api/reviews/products/{productId}", TEST_PRODUCT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].reviewText").value("Great product!"));
    }
}