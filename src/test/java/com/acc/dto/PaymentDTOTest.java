package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PaymentDTOTest {

    @Test
    @DisplayName("Test PaymentDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        PaymentDTO payment = new PaymentDTO();

        Long id = 1L;
        Long orderId = 101L;
        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = new BigDecimal("1500.00");
        String method = "CREDIT_CARD";
        String status = "COMPLETED";
        String username = "testuser_2026";

        // Act
        payment.setId(id);
        payment.setOrderId(orderId);
        payment.setPaymentDate(now);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setStatus(status);
        payment.setCustomerUsername(username);

        // Assert
        assertAll("PaymentDTO Property Verification",
                () -> assertEquals(id, payment.getId(), "ID should match"),
                () -> assertEquals(orderId, payment.getOrderId(), "Order ID should match"),
                () -> assertEquals(now, payment.getPaymentDate(), "Payment date should match"),
                () -> assertEquals(amount, payment.getAmount(), "Amount should match"),
                () -> assertEquals(method, payment.getPaymentMethod(), "Payment method should match"),
                () -> assertEquals(status, payment.getStatus(), "Status should match"),
                () -> assertEquals(username, payment.getCustomerUsername(), "Username should match")
        );
    }

    @Test
    @DisplayName("Test PaymentDTO Default State - Should initialize with nulls")
    void testDefaultState() {
        // Act
        PaymentDTO payment = new PaymentDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(payment.getId()),
                () -> assertNull(payment.getAmount()),
                () -> assertNull(payment.getPaymentDate()),
                () -> assertNull(payment.getCustomerUsername())
        );
    }
}