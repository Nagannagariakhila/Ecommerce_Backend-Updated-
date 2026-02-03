package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {

    private Invoice invoice;

    @BeforeEach
    void setUp() {
        invoice = new Invoice();
    }

    @Test
    @DisplayName("Should verify all basic Getters and Setters")
    void testGettersAndSetters() {
        Date now = new Date();
        List<InvoiceItem> items = new ArrayList<>();
        items.add(new InvoiceItem());

        invoice.setInvoiceNumber("INV-2026-001");
        invoice.setInvoiceDate(now);
        invoice.setCustomerName("John Doe");
        invoice.setCustomerEmail("john@example.com");
        invoice.setCustomerAddress("123 Java Lane");
        invoice.setTotalAmount(1500.75);
        invoice.setPaymentStatus("PAID");
        invoice.setItems(items);

        assertAll("Invoice Properties",
                () -> assertEquals("INV-2026-001", invoice.getInvoiceNumber()),
                () -> assertEquals(now, invoice.getInvoiceDate()),
                () -> assertEquals("John Doe", invoice.getCustomerName()),
                () -> assertEquals("john@example.com", invoice.getCustomerEmail()),
                () -> assertEquals("123 Java Lane", invoice.getCustomerAddress()),
                () -> assertEquals("PAID", invoice.getPaymentStatus()),
                () -> assertEquals(items, invoice.getItems()),
                () -> assertEquals(1, invoice.getItems().size())
        );
    }

    @Test
    @DisplayName("Should handle double precision correctly for TotalAmount")
    void testTotalAmountPrecision() {
        double expected = 1500.75;
        invoice.setTotalAmount(expected);

        // SonarQube Tip: Always use a delta when comparing doubles to avoid precision errors
        assertEquals(expected, invoice.getTotalAmount(), 0.001);
    }

    @Test
    @DisplayName("Should handle null list for items")
    void testNullItems() {
        invoice.setItems(null);
        assertNull(invoice.getItems());
    }

    @Test
    @DisplayName("Should verify separate fields for Email and Address")
    void testEmailAndAddressFields() {
        invoice.setCustomerEmail("support@acc.com");
        invoice.setCustomerAddress("456 Tech Park");

        assertEquals("support@acc.com", invoice.getCustomerEmail());
        assertEquals("456 Tech Park", invoice.getCustomerAddress());
    }
}