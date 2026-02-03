package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartDTOTest {

    @Test
    @DisplayName("Test CartDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        CartDTO cart = new CartDTO();

        Long id = 10L;
        Long customerId = 500L;
        LocalDateTime now = LocalDateTime.now();
        BigDecimal total = new BigDecimal("150.75");
        List<CartItemDTO> items = new ArrayList<>();
        items.add(new CartItemDTO()); // Mocking the presence of a nested item

        // Act
        cart.setId(id);
        cart.setCustomerId(customerId);
        cart.setCreatedAt(now);
        cart.setUpdatedAt(now);
        cart.setTotalAmount(total);
        cart.setCartItems(items);

        // Assert
        assertAll("CartDTO Property Verification",
                () -> assertEquals(id, cart.getId(), "ID should match"),
                () -> assertEquals(customerId, cart.getCustomerId(), "Customer ID should match"),
                () -> assertEquals(now, cart.getCreatedAt(), "CreatedAt should match"),
                () -> assertEquals(now, cart.getUpdatedAt(), "UpdatedAt should match"),
                () -> assertEquals(total, cart.getTotalAmount(), "Total amount should match"),
                () -> assertEquals(items, cart.getCartItems(), "Cart items list should match"),
                () -> assertEquals(1, cart.getCartItems().size(), "Cart items size should match")
        );
    }

    @Test
    @DisplayName("Test CartDTO Default State - Should initialize with nulls")
    void testDefaultState() {
        // Act
        CartDTO cart = new CartDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(cart.getId()),
                () -> assertNull(cart.getCustomerId()),
                () -> assertNull(cart.getCreatedAt()),
                () -> assertNull(cart.getUpdatedAt()),
                () -> assertNull(cart.getTotalAmount()),
                () -> assertNull(cart.getCartItems())
        );
    }
}