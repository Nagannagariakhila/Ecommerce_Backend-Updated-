package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CouponValidationTest {

    @Test
    @DisplayName("Test CouponValidation Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        CouponValidation validation = new CouponValidation();
        String expectedCode = "WINTER2026";
        Double expectedTotal = 1500.50;

        // Act
        validation.setCouponCode(expectedCode);
        validation.setCartTotal(expectedTotal);

        // Assert
        assertAll("Verify CouponValidation fields",
                () -> assertEquals(expectedCode, validation.getCouponCode(), "Coupon code should match"),
                () -> assertEquals(expectedTotal, validation.getCartTotal(), "Cart total should match")
        );
    }

    @Test
    @DisplayName("Test CouponValidation Default State - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        CouponValidation validation = new CouponValidation();

        // Assert
        assertAll("Verify initial state",
                () -> assertNull(validation.getCouponCode(), "Initial coupon code should be null"),
                () -> assertNull(validation.getCartTotal(), "Initial cart total should be null")
        );
    }
}