package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemDTOTest {

    @Test
    @DisplayName("Test OrderItemDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        OrderItemDTO orderItem = new OrderItemDTO();

        Long id = 5001L;
        ProductDTO productDetails = new ProductDTO(); // Mocking nested DTO
        int quantity = 3;
        BigDecimal price = new BigDecimal("100.00");
        Double discountPercentage = 15.0;
        BigDecimal discountedPrice = new BigDecimal("85.00");
        Long orderId = 1001L;

        // Act
        orderItem.setId(id);
        orderItem.setProductDetails(productDetails);
        orderItem.setQuantity(quantity);
        orderItem.setPrice(price);
        orderItem.setDiscountPercentage(discountPercentage);
        orderItem.setDiscountedPrice(discountedPrice);
        orderItem.setOrderId(orderId);

        // Assert
        assertAll("OrderItemDTO Property Verification",
                () -> assertEquals(id, orderItem.getId(), "ID should match"),
                () -> assertEquals(productDetails, orderItem.getProductDetails(), "Product details should match"),
                () -> assertEquals(quantity, orderItem.getQuantity(), "Quantity should match"),
                () -> assertEquals(price, orderItem.getPrice(), "Price should match"),
                () -> assertEquals(discountPercentage, orderItem.getDiscountPercentage(), "Discount percentage should match"),
                () -> assertEquals(discountedPrice, orderItem.getDiscountedPrice(), "Discounted price should match"),
                () -> assertEquals(orderId, orderItem.getOrderId(), "Order ID should match")
        );
    }

    @Test
    @DisplayName("Test OrderItemDTO Default State - Should initialize with Java defaults")
    void testDefaultState() {
        // Act
        OrderItemDTO orderItem = new OrderItemDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(orderItem.getId()),
                () -> assertNull(orderItem.getProductDetails()),
                () -> assertEquals(0, orderItem.getQuantity(), "Primitive int should default to 0"),
                () -> assertNull(orderItem.getPrice()),
                () -> assertNull(orderItem.getDiscountPercentage()),
                () -> assertNull(orderItem.getDiscountedPrice()),
                () -> assertNull(orderItem.getOrderId())
        );
    }
}