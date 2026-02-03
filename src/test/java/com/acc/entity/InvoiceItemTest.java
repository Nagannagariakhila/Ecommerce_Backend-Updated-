package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceItemTest {

    private InvoiceItem item;
    // Delta for double comparisons to satisfy SonarQube floating-point precision rules
    private static final double DELTA = 0.001;

    @BeforeEach
    void setUp() {
        item = new InvoiceItem();
    }

    @Test
    @DisplayName("Should verify basic Getters and Setters")
    void testGettersAndSetters() {
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(750.50);
        item.setSubtotal(1501.00);

        assertAll("InvoiceItem Properties",
                () -> assertEquals("Laptop", item.getProductName()),
                () -> assertEquals(2, item.getQuantity()),
                // Using delta to prevent precision-related test failures
                () -> assertEquals(750.50, item.getUnitPrice(), DELTA),
                () -> assertEquals(1501.00, item.getSubtotal(), DELTA)
        );
    }

    @Test
    @DisplayName("Should verify that setUnitPrice maps to the price field correctly")
    void testPriceFieldMapping() {
        double priceValue = 19.99;
        item.setUnitPrice(priceValue);

        // Verifying the getter returns what the setter provided
        assertEquals(priceValue, item.getUnitPrice(), DELTA);
    }

    @Test
    @DisplayName("Should handle zero and negative values for numeric fields")
    void testNumericBoundaries() {
        item.setQuantity(0);
        item.setUnitPrice(0.0);
        item.setSubtotal(-10.0);

        assertEquals(0, item.getQuantity());
        assertEquals(0.0, item.getUnitPrice(), DELTA);
        assertEquals(-10.0, item.getSubtotal(), DELTA);
    }
}