package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    private OrderItem orderItem;

    @BeforeEach
    void setUp() {
        orderItem = new OrderItem();
    }

    @Test
    @DisplayName("Should verify all Getters and Setters")
    void testGettersAndSetters() {
        Order order = new Order();
        Product product = new Product();
        BigDecimal price = new BigDecimal("100.00");
        BigDecimal discountedPrice = new BigDecimal("90.00");
        Double discountPercent = 10.0;
        Integer qty = 2;

        orderItem.setId(1L);
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(qty);
        orderItem.setPrice(price);
        orderItem.setDiscountPercentage(discountPercent);
        orderItem.setDiscountedPrice(discountedPrice);

        assertAll("OrderItem Properties",
                () -> assertEquals(1L, orderItem.getId()),
                () -> assertEquals(order, orderItem.getOrder()),
                () -> assertEquals(product, orderItem.getProduct()),
                () -> assertEquals(qty, orderItem.getQuantity()),
                () -> assertEquals(discountPercent, orderItem.getDiscountPercentage()),
                () -> assertEquals(0, price.compareTo(orderItem.getPrice()), "Price should match"),
                () -> assertEquals(0, discountedPrice.compareTo(orderItem.getDiscountedPrice()), "Discounted price should match")
        );
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        OrderItem item = new OrderItem();
        assertNotNull(item, "JPA requires a non-null instance via default constructor");
    }

    @Test
    @DisplayName("Should handle null relationships gracefully")
    void testNullRelationships() {
        orderItem.setOrder(null);
        orderItem.setProduct(null);

        assertNull(orderItem.getOrder(), "Order should be null");
        assertNull(orderItem.getProduct(), "Product should be null");
    }

    @Test
    @DisplayName("Should verify numeric precision handling")
    void testNumericValues() {
        BigDecimal highPrecision = new BigDecimal("123.4567");
        orderItem.setPrice(highPrecision);


        assertEquals(0, highPrecision.compareTo(orderItem.getPrice()), "High precision values should be numerically equal");
    }
}