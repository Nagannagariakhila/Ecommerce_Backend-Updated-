package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthRequestDTOTest {

    @Test
    @DisplayName("Test Parameterized Constructor - Should initialize with provided values")
    void testParameterizedConstructor() {
        // Arrange & Act
        String expectedEmail = "user@example.com";
        String expectedPassword = "password123";
        AuthRequestDTO authRequest = new AuthRequestDTO(expectedEmail, expectedPassword);

        // Assert
        assertAll("Verify constructor initialization",
                () -> assertEquals(expectedEmail, authRequest.getEmail(), "Email should be set correctly"),
                () -> assertEquals(expectedPassword, authRequest.getPassword(), "Password should be set correctly")
        );
    }

    @Test
    @DisplayName("Test Setters and Getters - Should update and retrieve field values")
    void testSettersAndGetters() {
        // Arrange
        AuthRequestDTO authRequest = new AuthRequestDTO();
        String newEmail = "new@example.com";
        String newPassword = "newPassword456";

        // Act
        authRequest.setEmail(newEmail);
        authRequest.setPassword(newPassword);

        // Assert
        assertAll("Verify getters and setters",
                () -> assertEquals(newEmail, authRequest.getEmail()),
                () -> assertEquals(newPassword, authRequest.getPassword())
        );
    }

    @Test
    @DisplayName("Test Default Constructor - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        AuthRequestDTO authRequest = new AuthRequestDTO();

        // Assert
        assertAll("Verify default state",
                () -> assertNull(authRequest.getEmail()),
                () -> assertNull(authRequest.getPassword())
        );
    }
}