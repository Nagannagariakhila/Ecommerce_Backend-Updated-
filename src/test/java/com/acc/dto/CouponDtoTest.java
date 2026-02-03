package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CouponDtoTest {

    @Test
    @DisplayName("Test CouponDto Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        CouponDto coupon = new CouponDto();

        Long id = 100L;
        String code = "SAVE50";
        String discountType = "PERCENTAGE";
        Double discountValue = 50.0;
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(30);
        Double minVal = 1000.0;
        Integer limit = 100;
        Integer used = 10;
        String occasion = "DIWALI_SALE";

        // Act
        coupon.setId(id);
        coupon.setCode(code);
        coupon.setDiscountType(discountType);
        coupon.setDiscountValue(discountValue);
        coupon.setStartDate(start);
        coupon.setEndDate(end);
        coupon.setMinCartValue(minVal);
        coupon.setActive(true);
        coupon.setUsageLimit(limit);
        coupon.setTimesUsed(used);
        coupon.setOccasion(occasion);

        // Assert
        assertAll("CouponDto Property Verification",
                () -> assertEquals(id, coupon.getId()),
                () -> assertEquals(code, coupon.getCode()),
                () -> assertEquals(discountType, coupon.getDiscountType()),
                () -> assertEquals(discountValue, coupon.getDiscountValue()),
                () -> assertEquals(start, coupon.getStartDate()),
                () -> assertEquals(end, coupon.getEndDate()),
                () -> assertEquals(minVal, coupon.getMinCartValue()),
                () -> assertTrue(coupon.isActive()),
                () -> assertEquals(limit, coupon.getUsageLimit()),
                () -> assertEquals(used, coupon.getTimesUsed()),
                () -> assertEquals(occasion, coupon.getOccasion())
        );
    }

    @Test
    @DisplayName("Test CouponDto Default State - Should initialize with Java defaults")
    void testDefaultConstructor() {
        // Act
        CouponDto coupon = new CouponDto();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(coupon.getId()),
                () -> assertNull(coupon.getCode()),
                () -> assertFalse(coupon.isActive(), "Primitive boolean should default to false"),
                () -> assertNull(coupon.getStartDate())
        );
    }

    @Test
    @DisplayName("Test Active Toggle - Should handle boolean changes correctly")
    void testActiveToggle() {
        CouponDto coupon = new CouponDto();

        coupon.setActive(true);
        assertTrue(coupon.isActive());

        coupon.setActive(false);
        assertFalse(coupon.isActive());
    }
}