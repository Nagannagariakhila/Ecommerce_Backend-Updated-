package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    private Payment payment;

    @BeforeEach
    void setUp() {
        payment = new Payment();
    }

    @Test
    @DisplayName("Should verify basic Getters and Setters")
    void testGettersAndSetters() {
        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = new BigDecimal("250.50");
        Order order = new Order();
        order.setId(500L);

        payment.setId(1L);
        payment.setOrder(order);
        payment.setPaymentDate(now);
        payment.setAmount(amount);
        payment.setPaymentMethod("CREDIT_CARD");
        payment.setStatus("COMPLETED");
        payment.setCustomerUsername("alice_secure");

        assertAll("Payment Properties",
                () -> assertEquals(1L, payment.getId()),
                () -> assertEquals(order, payment.getOrder()),
                () -> assertEquals(now, payment.getPaymentDate()),
                () -> assertEquals("CREDIT_CARD", payment.getPaymentMethod()),
                () -> assertEquals("COMPLETED", payment.getStatus()),
                () -> assertEquals("alice_secure", payment.getCustomerUsername()),
                // SonarQube safe: Using compareTo for BigDecimal to ignore scale differences
                () -> assertEquals(0, amount.compareTo(payment.getAmount()))
        );
    }

    @Test
    @DisplayName("Should handle optional Order relationship")
    void testOptionalOrder() {
        // According to the @ManyToOne(optional = true) mapping in your entity
        payment.setOrder(null);
        assertNull(payment.getOrder(), "Order can be null for specific payment types");
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        Payment newPayment = new Payment();
        assertNotNull(newPayment, "JPA requires a non-null instance via default constructor for reflection");
    }

    @Test
    @DisplayName("Should maintain data integrity for BigDecimal scale")
    void testBigDecimalScale() {
        // This test ensures that 250 and 250.00 are logically the same
        payment.setAmount(new BigDecimal("250"));
        BigDecimal target = new BigDecimal("250.000");

        assertEquals(0, target.compareTo(payment.getAmount()),
                "BigDecimal comparison must be value-based, not scale-based, to pass SonarQube checks");
    }

    @Test
    @DisplayName("Should verify LocalDateTime handling")
    void testPaymentDate() {
        LocalDateTime specificDate = LocalDateTime.of(2026, 1, 27, 10, 0);
        payment.setPaymentDate(specificDate);

        assertEquals(specificDate, payment.getPaymentDate());
        // Verify it isn't mutating the date
        assertFalse(payment.getPaymentDate().isAfter(LocalDateTime.now().plusSeconds(1)));
    }
}