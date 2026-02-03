package com.acc.dto;

import com.acc.entity.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductDTOTest {

    @Test
    @DisplayName("Test ProductDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        ProductDTO product = new ProductDTO();

        Long id = 101L;
        String name = "Organic Apple";
        String description = "Fresh Gala Apples";
        List<String> images = Arrays.asList("apple1.jpg", "apple2.jpg");
        BigDecimal price = new BigDecimal("5.99");
        Integer stock = 100;

        // Using a valid constant from your Category enum
        Category category = Category.FRUITS;

        Double discount = 5.0;
        BigDecimal discountedPrice = new BigDecimal("5.69");
        boolean active = true;

        // Act
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setImages(images);
        product.setPrice(price);
        product.setStockQuantity(stock);
        product.setCategory(category);
        product.setDiscountPercentage(discount);
        product.setDiscountedPrice(discountedPrice);
        product.setActive(active);

        // Assert
        assertAll("ProductDTO Property Verification",
                () -> assertEquals(id, product.getId()),
                () -> assertEquals(name, product.getName()),
                () -> assertEquals(description, product.getDescription()),
                () -> assertEquals(images, product.getImages()),
                () -> assertEquals(price, product.getPrice()),
                () -> assertEquals(stock, product.getStockQuantity()),
                () -> assertEquals(Category.FRUITS, product.getCategory(), "Category should match the assigned Enum constant"),
                () -> assertEquals(discount, product.getDiscountPercentage()),
                () -> assertEquals(discountedPrice, product.getDiscountedPrice()),
                () -> assertTrue(product.isActive(), "Active flag should be true")
        );
    }

    @Test
    @DisplayName("Test ProductDTO Default State - Should initialize with Java defaults")
    void testDefaultState() {
        // Act
        ProductDTO product = new ProductDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(product.getId()),
                () -> assertNull(product.getCategory(), "Category should be null by default"),
                () -> assertFalse(product.isActive(), "Boolean should default to false")
        );
    }

    @Test
    @DisplayName("Test Category Update - Should allow changing between different Enum constants")
    void testCategoryUpdate() {
        ProductDTO product = new ProductDTO();

        product.setCategory(Category.DAIRY);
        assertEquals(Category.DAIRY, product.getCategory());

        product.setCategory(Category.VEGETABLES);
        assertEquals(Category.VEGETABLES, product.getCategory());
    }
}