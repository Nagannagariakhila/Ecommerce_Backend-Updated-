package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CouponTest {

    private Coupon coupon;

    @BeforeEach
    void setUp() {
        coupon = new Coupon();
    }

    @Test
    @DisplayName("Should verify all Getters and Setters")
    void testGettersAndSetters() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(10);

        coupon.setId(1L);
        coupon.setCode("SAVE50");
        coupon.setDiscountType("PERCENTAGE");
        coupon.setDiscountValue(50.0);
        coupon.setStartDate(start);
        coupon.setEndDate(end);
        coupon.setMinCartValue(500.0);
        coupon.setActive(false);
        coupon.setUsageLimit(100);
        coupon.setTimesUsed(5);
        coupon.setOccasion("NEWYEAR");

        assertAll("Coupon Properties",
                () -> assertEquals(1L, coupon.getId()),
                () -> assertEquals("SAVE50", coupon.getCode()),
                () -> assertEquals("PERCENTAGE", coupon.getDiscountType()),
                () -> assertEquals(50.0, coupon.getDiscountValue()),
                () -> assertEquals(start, coupon.getStartDate()),
                () -> assertEquals(end, coupon.getEndDate()),
                () -> assertEquals(500.0, coupon.getMinCartValue()),
                () -> assertFalse(coupon.isActive()),
                () -> assertEquals(100, coupon.getUsageLimit()),
                () -> assertEquals(5, coupon.getTimesUsed()),
                () -> assertEquals("NEWYEAR", coupon.getOccasion())
        );
    }

    @Test
    @DisplayName("Should verify default values for new Coupon")
    void testDefaultValues() {
        // Covering initialization logic defined in the entity fields
        assertTrue(coupon.isActive(), "Coupon should be active by default");
        assertEquals(0, coupon.getTimesUsed(), "timesUsed should default to 0");
    }

    @Test
    @DisplayName("Should handle null values for optional fields")
    void testOptionalFields() {
        coupon.setCode("FREESHIP");
        coupon.setOccasion(null);

        assertNull(coupon.getOccasion());
        assertEquals("FREESHIP", coupon.getCode());
    }
}