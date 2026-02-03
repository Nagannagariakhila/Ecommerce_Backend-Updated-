package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OtpTest {

    private Otp otp;

    @BeforeEach
    void setUp() {
        otp = new Otp();
    }

    @Test
    @DisplayName("Should verify all Getters and Setters")
    void testGettersAndSetters() {
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);
        String email = "user@acc.com";
        String code = "123456";

        otp.setId(1L);
        otp.setEmail(email);
        otp.setCode(code);
        otp.setExpiryTime(expiry);

        assertAll("Otp Properties",
                () -> assertEquals(1L, otp.getId()),
                () -> assertEquals(email, otp.getEmail()),
                () -> assertEquals(code, otp.getCode()),
                () -> assertEquals(expiry, otp.getExpiryTime())
        );
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        Otp newOtp = new Otp();
        assertNotNull(newOtp, "JPA requires a non-null instance via default constructor");
    }

    @Test
    @DisplayName("Should handle null values for fields before persistence")
    void testNullValues() {
        otp.setEmail(null);
        otp.setCode(null);
        otp.setExpiryTime(null);

        assertNull(otp.getEmail());
        assertNull(otp.getCode());
        assertNull(otp.getExpiryTime());
    }

    @Test
    @DisplayName("Should verify temporal data consistency")
    void testExpiryTimeLogic() {
        LocalDateTime futureDate = LocalDateTime.of(2026, 12, 31, 23, 59);
        otp.setExpiryTime(futureDate);

        assertEquals(futureDate, otp.getExpiryTime(), "Expiry time should persist exactly as set");
        assertTrue(otp.getExpiryTime().isAfter(LocalDateTime.now()), "Expiry time should be in the future");
    }
}