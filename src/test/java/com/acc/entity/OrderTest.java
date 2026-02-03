package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order();
    }

    @Test
    @DisplayName("Should verify basic Getters and Setters")
    void testGettersAndSetters() {
        LocalDateTime now = LocalDateTime.now();
        Customer customer = new Customer();
        Address address = new Address();

        order.setId(1L);
        order.setOrderCode("ORD-123");
        order.setOrderDate(now);
        order.setStatus("PENDING");
        order.setCustomer(customer);
        order.setShippingAddress(address);

        assertAll("Order Basic Properties",
                () -> assertEquals(1L, order.getId()),
                () -> assertEquals("ORD-123", order.getOrderCode()),
                () -> assertEquals(now, order.getOrderDate()),
                () -> assertEquals("PENDING", order.getStatus()),
                () -> assertEquals(customer, order.getCustomer()),
                () -> assertEquals(address, order.getShippingAddress())
        );
    }

    @Test
    @DisplayName("Should calculate net total correctly in validateAmounts")
    void testValidateAmountsCalculation() {
        order.setDiscountedAmount(new BigDecimal("100.00"));
        order.setCouponAmount(new BigDecimal("20.00"));

        order.validateAmounts();
        assertEquals(0, new BigDecimal("80.00").compareTo(order.getTotalAmount()),
                "Total amount should be discountedAmount minus couponAmount");
    }

    @Test
    @DisplayName("Should ensure totalAmount is never negative")
    void testValidateAmountsNegativePrevention() {
        order.setDiscountedAmount(new BigDecimal("100.00"));
        order.setCouponAmount(new BigDecimal("150.00"));
        order.validateAmounts();
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getTotalAmount()),
                "Total amount should default to zero if coupon exceeds discounted price");
    }

    @Test
    @DisplayName("Should handle null amounts by defaulting to zero in validateAmounts")
    void testValidateAmountsWithNulls() {
        order.setDiscountedAmount(null);
        order.setCouponAmount(null);

        order.validateAmounts();

        assertNotNull(order.getDiscountedAmount(), "Discounted amount should be initialized to zero if null");
        assertNotNull(order.getCouponAmount(), "Coupon amount should be initialized to zero if null");

        // UPDATED: Use assertEquals for the final total comparison
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getTotalAmount()),
                "Total amount should be zero when inputs are null");
    }

    @Test
    @DisplayName("Should maintain bidirectional relationship with OrderItems")
    void testOrderItemsRelationship() {
        OrderItem item = new OrderItem();

        order.addOrderItem(item);
        assertTrue(order.getOrderItems().contains(item), "Item should be in the order list");
        assertEquals(order, item.getOrder(), "Item back-reference to order should be set");

        order.removeOrderItem(item);
        assertFalse(order.getOrderItems().contains(item), "Item should be removed from the order list");
        assertNull(item.getOrder(), "Item back-reference should be cleared");
    }

    @Test
    @DisplayName("Should replace order items list correctly")
    void testSetOrderItems() {
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem());

        order.setOrderItems(items);
        assertEquals(1, order.getOrderItems().size(), "List size should be 1");
        assertEquals(items, order.getOrderItems(), "List reference should match");
    }
}