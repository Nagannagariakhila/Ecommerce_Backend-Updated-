package com.acc.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    @DisplayName("Should verify all expected enum constants exist")
    void testEnumConstants() {
        Category[] categories = Category.values();

        assertEquals(7, categories.length, "Category enum should have exactly 7 constants");
        assertAll("Enum Constants Presence",
                () -> assertEquals(Category.FRUITS, Category.valueOf("FRUITS")),
                () -> assertEquals(Category.VEGETABLES, Category.valueOf("VEGETABLES")),
                () -> assertEquals(Category.DAIRY, Category.valueOf("DAIRY")),
                () -> assertEquals(Category.MEAT, Category.valueOf("MEAT")),
                () -> assertEquals(Category.BAKERY, Category.valueOf("BAKERY")),
                () -> assertEquals(Category.BEVERAGES, Category.valueOf("BEVERAGES")),
                () -> assertEquals(Category.SNACKS, Category.valueOf("SNACKS"))
        );
    }

    @ParameterizedTest
    @EnumSource(Category.class)
    @DisplayName("Should verify each enum name matches its string representation")
    void testEnumNames(Category category) {
        assertNotNull(category.name());
        assertEquals(category.name(), category.toString());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for invalid enum name")
    void testInvalidEnumValue() {
        assertThrows(IllegalArgumentException.class, () -> {
            Category.valueOf("NON_EXISTENT_CATEGORY");
        });
    }

    @Test
    @DisplayName("Should verify enum ordinal positions if logic depends on it")
    void testEnumOrdinals() {
        // This ensures the order isn't accidentally changed, which can break DB mappings
        assertEquals(0, Category.FRUITS.ordinal());
        assertEquals(1, Category.VEGETABLES.ordinal());
        assertEquals(6, Category.SNACKS.ordinal());
    }
}