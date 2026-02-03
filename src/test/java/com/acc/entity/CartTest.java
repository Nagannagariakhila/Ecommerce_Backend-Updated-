package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {

    private Cart cart;
    private Customer customer;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        customer = new Customer();
        customer.setId(100L);
    }

    @Test
    @DisplayName("Should verify basic Getters and Setters")
    void testGettersAndSetters() {
        LocalDateTime now = LocalDateTime.now();
        cart.setId(1L);
        cart.setCustomer(customer);
        cart.setCreatedAt(now);
        cart.setUpdatedAt(now);
        cart.setTotalAmount(BigDecimal.TEN);
        cart.setDiscountAmount(BigDecimal.ZERO);
        cart.setDiscountedAmount(BigDecimal.TEN);

        assertAll("Cart Basic Properties",
                () -> assertEquals(1L, cart.getId()),
                () -> assertEquals(customer, cart.getCustomer()),
                () -> assertEquals(now, cart.getCreatedAt()),
                () -> assertEquals(now, cart.getUpdatedAt()),
                () -> assertEquals(0, BigDecimal.TEN.compareTo(cart.getTotalAmount()), "Total amount should be 10")
        );
    }

    @Test
    @DisplayName("Should maintain bidirectional relationship with CartItems")
    void testAddRemoveCartItem() {
        CartItem item = new CartItem();
        item.setId(50L);

        cart.addCartItem(item);
        assertEquals(1, cart.getCartItems().size());
        assertEquals(cart, item.getCart());

        cart.removeCartItem(item);
        assertEquals(0, cart.getCartItems().size());
        assertNull(item.getCart());
    }

    @Test
    @DisplayName("Should correctly recalculate totals (Fixes Scale Mismatch Error)")
    void testRecalculateTotals() {
        CartItem item = new CartItem() {
            @Override
            public BigDecimal getDiscountedPrice() {
                return getPrice();
            }
        };
        item.setPrice(new BigDecimal("100.00"));
        item.setQuantity(2);

        cart.addCartItem(item);
        cart.recalculateTotals();
        assertEquals(0, new BigDecimal("200.00").compareTo(cart.getTotalAmount()), "Total amount calculation mismatch");
        assertEquals(0, BigDecimal.ZERO.compareTo(cart.getDiscountAmount()), "Discount amount should be zero");
    }

    @Test
    @DisplayName("Should reset totals when cart becomes empty")
    void testRecalculateEmptyCart() {
        cart.setTotalAmount(new BigDecimal("500.00"));
        cart.recalculateTotals();
        assertEquals(0, BigDecimal.ZERO.compareTo(cart.getTotalAmount()), "Total amount should reset to zero");
        assertEquals(0, BigDecimal.ZERO.compareTo(cart.getDiscountedAmount()), "Discounted amount should reset to zero");
    }

    @Test
    @DisplayName("Should verify JPA lifecycle hooks manually")
    void testLifecycleHooks() {
        cart.onCreate();
        assertNotNull(cart.getCreatedAt());
        assertEquals(0, BigDecimal.ZERO.compareTo(cart.getTotalAmount()), "Total amount should be initialized to zero");

        cart.onUpdate();
        assertNotNull(cart.getUpdatedAt());
    }

    @Test
    @DisplayName("Should verify equals and hashCode contract")
    void testEqualsAndHashCode() {
        Cart cart1 = new Cart();
        cart1.setId(1L);
        Cart cart2 = new Cart();
        cart2.setId(1L);
        Cart cart3 = new Cart();
        cart3.setId(2L);

        assertEquals(cart1, cart2);
        assertNotEquals(cart1, cart3);
        assertEquals(cart1.hashCode(), cart2.hashCode());
    }

    @Test
    @DisplayName("Should verify toString output handles null customer safely")
    void testToString() {
        cart.setId(1L);
        cart.setCustomer(null);
        String result = cart.toString();
        assertTrue(result.contains("customerId=null"));

        cart.setCustomer(customer);
        assertTrue(cart.toString().contains("customerId=100"));
    }

    @Test
    @DisplayName("Should replace item list via helper while maintaining references")
    void testSetCartItems() {
        CartItem item = new CartItem();
        cart.setCartItems(List.of(item));

        assertEquals(1, cart.getCartItems().size());
        assertEquals(cart, cart.getCartItems().get(0).getCart());
    }
}