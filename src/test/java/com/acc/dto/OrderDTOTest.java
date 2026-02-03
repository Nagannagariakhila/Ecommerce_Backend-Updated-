package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderDTOTest {

    @Test
    @DisplayName("Test OrderDTO Getters and Setters - Should maintain data integrity across all 16 fields")
    void testGettersAndSetters() {
        // Arrange
        OrderDTO order = new OrderDTO();

        Long id = 1001L;
        String customerCode = "CUST-001";
        String orderCode = "ORD-2026-X";
        LocalDateTime now = LocalDateTime.now();
        BigDecimal total = new BigDecimal("500.00");
        String status = "PENDING";
        List<OrderItemDTO> items = new ArrayList<>();
        items.add(new OrderItemDTO());

        Long customerId = 50L;
        String username = "jdoe_shop";
        Long addressId = 200L;
        String shippingAddr = "123 Maple St, Noida, UP";
        String firstName = "John";
        String lastName = "Doe";
        BigDecimal discount = new BigDecimal("50.00");
        BigDecimal discounted = new BigDecimal("450.00");
        BigDecimal coupon = new BigDecimal("10.00");

        // Act
        order.setId(id);
        order.setCustomerCode(customerCode);
        order.setOrderCode(orderCode);
        order.setOrderDate(now);
        order.setTotalAmount(total);
        order.setStatus(status);
        order.setOrderItems(items);
        order.setCustomerId(customerId);
        order.setCustomerUsername(username);
        order.setAddressId(addressId);
        order.setShippingAddressString(shippingAddr);
        order.setCustomerFirstName(firstName);
        order.setCustomerLastName(lastName);
        order.setDiscountAmount(discount);
        order.setDiscountedAmount(discounted);
        order.setCouponAmount(coupon);

        // Assert
        assertAll("OrderDTO Property Verification",
                () -> assertEquals(id, order.getId()),
                () -> assertEquals(customerCode, order.getCustomerCode()),
                () -> assertEquals(orderCode, order.getOrderCode()),
                () -> assertEquals(now, order.getOrderDate()),
                () -> assertEquals(total, order.getTotalAmount()),
                () -> assertEquals(status, order.getStatus()),
                () -> assertEquals(items, order.getOrderItems()),
                () -> assertEquals(customerId, order.getCustomerId()),
                () -> assertEquals(username, order.getCustomerUsername()),
                () -> assertEquals(addressId, order.getAddressId()),
                () -> assertEquals(shippingAddr, order.getShippingAddressString()),
                () -> assertEquals(firstName, order.getCustomerFirstName()),
                () -> assertEquals(lastName, order.getCustomerLastName()),
                () -> assertEquals(discount, order.getDiscountAmount()),
                () -> assertEquals(discounted, order.getDiscountedAmount()),
                () -> assertEquals(coupon, order.getCouponAmount())
        );
    }

    @Test
    @DisplayName("Test OrderDTO Default State - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        OrderDTO order = new OrderDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(order.getId()),
                () -> assertNull(order.getOrderDate()),
                () -> assertNull(order.getTotalAmount()),
                () -> assertNull(order.getOrderItems()),
                () -> assertNull(order.getCouponAmount())
        );
    }
}