package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartItemDTOTest {

    @Test
    @DisplayName("Test CartItemDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        CartItemDTO cartItem = new CartItemDTO();

        Long id = 1L;
        Long productId = 101L;
        String productName = "Wireless Mouse";
        BigDecimal price = new BigDecimal("50.00");
        Double discountPercentage = 10.0;
        BigDecimal discountedPrice = new BigDecimal("45.00");
        Integer quantity = 2;

        // Act
        cartItem.setId(id);
        cartItem.setProductId(productId);
        cartItem.setProductName(productName);
        cartItem.setPrice(price);
        cartItem.setDiscountPercentage(discountPercentage);
        cartItem.setDiscountedPrice(discountedPrice);
        cartItem.setQuantity(quantity);

        // Assert
        assertAll("CartItemDTO Property Verification",
                () -> assertEquals(id, cartItem.getId()),
                () -> assertEquals(productId, cartItem.getProductId()),
                () -> assertEquals(productName, cartItem.getProductName()),
                () -> assertEquals(price, cartItem.getPrice()),
                () -> assertEquals(discountPercentage, cartItem.getDiscountPercentage()),
                () -> assertEquals(discountedPrice, cartItem.getDiscountedPrice()),
                () -> assertEquals(quantity, cartItem.getQuantity())
        );
    }

    @Test
    @DisplayName("Test CartItemDTO Default State - Should initialize with nulls")
    void testDefaultValues() {
        // Act
        CartItemDTO cartItem = new CartItemDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(cartItem.getId()),
                () -> assertNull(cartItem.getProductId()),
                () -> assertNull(cartItem.getProductName()),
                () -> assertNull(cartItem.getPrice()),
                () -> assertNull(cartItem.getDiscountPercentage()),
                () -> assertNull(cartItem.getDiscountedPrice()),
                () -> assertNull(cartItem.getQuantity())
        );
    }
}