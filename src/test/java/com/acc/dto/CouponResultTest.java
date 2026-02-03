package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CouponResultTest {

    @Test
    @DisplayName("Test Parameterized Constructor - Should map all fields correctly")
    void testParameterizedConstructor() {
        // Arrange
        String expectedMessage = "Coupon applied successfully";
        Double expectedDiscount = 150.0;
        String expectedCode = "SAVE150";

        // Act
        CouponResult result = new CouponResult(expectedMessage, expectedDiscount, expectedCode);

        // Assert
        assertAll("Verify constructor mapping",
                () -> assertEquals(expectedMessage, result.getMessage(), "Message should match"),
                () -> assertEquals(expectedDiscount, result.getDiscountAmount(), "Discount amount should match"),
                () -> assertEquals(expectedCode, result.getCouponCode(), "Coupon code should match")
        );
    }

    @Test
    @DisplayName("Test Setters and Getters - Should update and retrieve values accurately")
    void testSettersAndGetters() {
        // Arrange
        CouponResult result = new CouponResult();
        String newMessage = "Invalid coupon";
        Double newDiscount = 0.0;
        String newCode = "EXPIRED10";

        // Act
        result.setMessage(newMessage);
        result.setDiscountAmount(newDiscount);
        result.setCouponCode(newCode);

        // Assert
        assertAll("Verify individual property updates",
                () -> assertEquals(newMessage, result.getMessage()),
                () -> assertEquals(newDiscount, result.getDiscountAmount()),
                () -> assertEquals(newCode, result.getCouponCode())
        );
    }

    @Test
    @DisplayName("Test Default Constructor - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        CouponResult result = new CouponResult();

        // Assert
        assertAll("Verify initial state",
                () -> assertNull(result.getMessage()),
                () -> assertNull(result.getDiscountAmount()),
                () -> assertNull(result.getCouponCode())
        );
    }
}