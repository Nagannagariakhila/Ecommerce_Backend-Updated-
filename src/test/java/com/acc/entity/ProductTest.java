package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
    }

    @Test
    @DisplayName("Should verify All-Args Constructor and basic Getters/Setters")
    void testProductConstructorAndAccessors() {
        BigDecimal price = new BigDecimal("100.00");
        Product p = new Product(1L, "Apple", "Fresh fruit", "url1,url2", price, 50, Category.FRUITS);

        assertAll("Product basic properties",
                () -> assertEquals(1L, p.getId()),
                () -> assertEquals("Apple", p.getName()),
                () -> assertEquals("Fresh fruit", p.getDescription()),
                () -> assertEquals(Category.FRUITS, p.getCategory()),
                () -> assertEquals(50, p.getStockQuantity()),
                () -> assertEquals(0, price.compareTo(p.getPrice()), "Price should match")
        );
    }

    @Test
    @DisplayName("Should correctly split comma-separated image URLs into a List")
    void testGetImageUrlsList() {
        product.setRawImageUrls("img1.jpg,img2.jpg,img3.png");
        List<String> urls = product.getImageUrlsList();
        assertEquals(3, urls.size());
        assertEquals("img1.jpg", urls.get(0));
        product.setRawImageUrls(null);
        assertTrue(product.getImageUrlsList().isEmpty());
        product.setRawImageUrls("");
        assertTrue(product.getImageUrlsList().isEmpty());
    }

    @Test
    @DisplayName("Should correctly join List of URLs into a single comma-separated String")
    void testSetImageUrlsList() {
        List<String> urls = Arrays.asList("a.png", "b.png");
        product.setImageUrlsList(urls);
        assertEquals("a.png,b.png", product.getRawImageUrls());

        product.setImageUrlsList(null);
        assertNull(product.getRawImageUrls());
    }

    @Test
    @DisplayName("Should calculate discounted price correctly with rounding")
    void testGetDiscountedPrice() {
        product.setPrice(new BigDecimal("100.00"));
        product.setDiscountPercentage(10.0);
        BigDecimal expected = new BigDecimal("90.00");
        assertEquals(0, expected.compareTo(product.getDiscountedPrice()), "Discounted price calculation error");
        product.setDiscountPercentage(0.0);
        assertEquals(0, new BigDecimal("100.00").compareTo(product.getDiscountedPrice()));
        product.setDiscountPercentage(null);
        assertEquals(0, new BigDecimal("100.00").compareTo(product.getDiscountedPrice()));
    }

    @Test
    @DisplayName("Should handle complex rounding for discounted prices")
    void testDiscountedPriceRounding() {
        product.setPrice(new BigDecimal("99.99"));
        product.setDiscountPercentage(15.0);
        BigDecimal result = product.getDiscountedPrice();
        assertEquals(2, result.scale(), "Resulting price should be scaled to 2 decimal places");
        assertEquals(0, new BigDecimal("84.99").compareTo(result), "Rounding logic mismatch");
    }

    @Test
    @DisplayName("Should verify default values for new Product")
    void testDefaultValues() {
        assertTrue(product.isActive());
        assertEquals(0.0, product.getDiscountPercentage());
        assertEquals(0.0, product.getAverageRating());
    }

    @Test
    @DisplayName("Should verify miscellaneous properties")
    void testMiscProperties() {
        product.setActive(false);
        product.setAverageRating(4.5);

        assertFalse(product.isActive());
        assertEquals(4.5, product.getAverageRating());
    }
}