package com.acc.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CartItemTest {

    @Test
    @DisplayName("Should verify Getters, Setters and All-Args Constructor")
    void testCartItemProperties() {
        Cart cart = new Cart();
        cart.setId(10L);
        Product product = new Product();
        product.setId(50L);
        BigDecimal price = new BigDecimal("99.99");
        Integer qty = 3;
        CartItem item = new CartItem(1L, cart, product, qty, price);
        assertAll("CartItem properties",
                () -> assertEquals(1L, item.getId()),
                () -> assertEquals(cart, item.getCart()),
                () -> assertEquals(product, item.getProduct()),
                () -> assertEquals(qty, item.getQuantity()),
                () -> assertEquals(0, price.compareTo(item.getPrice()), "Price should match numerically")
        );
        item.setId(2L);
        assertEquals(2L, item.getId());
    }

    @Test
    @DisplayName("Should correctly calculate item total (price * quantity)")
    void testGetItemTotal() {
        CartItem item = new CartItem();
        item.setPrice(new BigDecimal("150.00"));
        item.setQuantity(2);
        BigDecimal expected = new BigDecimal("300.00");
        assertNotNull(item.getItemTotal());
        assertEquals(0, expected.compareTo(item.getItemTotal()), "Item total calculation mismatch");
    }

    @Test
    @DisplayName("Should return Zero for item total if price or quantity is missing")
    void testGetItemTotalWithNulls() {
        CartItem item = new CartItem();
        assertEquals(0, BigDecimal.ZERO.compareTo(item.getItemTotal()), "Total should be zero when fields are null");
        item.setPrice(BigDecimal.TEN);
        assertEquals(0, BigDecimal.ZERO.compareTo(item.getItemTotal()), "Total should be zero when quantity is null");
    }

    @Test
    @DisplayName("Should handle toString even with null relationships")
    void testToString() {
        CartItem item = new CartItem();
        item.setId(1L);

        String result = item.toString();

        assertAll("ToString content",
                () -> assertTrue(result.contains("id=1")),
                () -> assertTrue(result.contains("cartId=null")),
                () -> assertTrue(result.contains("productId=null"))
        );
    }

    @Test
    @DisplayName("Should verify equals and hashCode based on ID and Class type")
    void testEqualsAndHashCode() {
        CartItem item1 = new CartItem();
        item1.setId(100L);

        CartItem item2 = new CartItem();
        item2.setId(100L);

        CartItem item3 = new CartItem();
        item3.setId(200L);
        assertEquals(item1, item2);
        assertNotEquals(item1, item3);
        assertNotEquals(null, item1);
        assertNotEquals(new Object(), item1);
        assertEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    @DisplayName("Should verify current implementation of getDiscountedPrice returns null")
    void testGetDiscountedPrice() {
        CartItem item = new CartItem();
        assertNull(item.getDiscountedPrice());
    }
}