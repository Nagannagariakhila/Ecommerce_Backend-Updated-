package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddItemToCartRequestDTOTest {

    @Test
    @DisplayName("Test Getters and Setters - Should correctly hold and return values")
    void testGettersAndSetters() {
        // Arrange
        AddItemToCartRequestDTO request = new AddItemToCartRequestDTO();
        Long expectedProductId = 101L;
        Integer expectedQuantity = 5;

        // Act
        request.setProductId(expectedProductId);
        request.setQuantity(expectedQuantity);

        // Assert
        assertAll("Verify DTO fields",
                () -> assertEquals(expectedProductId, request.getProductId(), "Product ID should match"),
                () -> assertEquals(expectedQuantity, request.getQuantity(), "Quantity should match")
        );
    }

    @Test
    @DisplayName("Test Default Constructor - Should initialize with null values")
    void testDefaultConstructor() {
        // Act
        AddItemToCartRequestDTO request = new AddItemToCartRequestDTO();

        // Assert
        assertNull(request.getProductId(), "Initial Product ID should be null");
        assertNull(request.getQuantity(), "Initial Quantity should be null");
    }
}