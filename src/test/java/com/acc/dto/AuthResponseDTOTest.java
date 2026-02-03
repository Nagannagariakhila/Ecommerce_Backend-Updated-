package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthResponseDTOTest {

    @Test
    @DisplayName("Test Full Parameterized Constructor - Should map all fields")
    void testFullConstructor() {
        // Arrange
        UserDTO user = new UserDTO();
        user.setId(1L);
        String token = "jwt-token";
        String message = "Success";
        String role = "ADMIN";

        // Act
        AuthResponseDTO response = new AuthResponseDTO(token, message, role, user);

        // Assert
        assertAll("Verify full constructor",
                () -> assertEquals(token, response.getToken()),
                () -> assertEquals(message, response.getMessage()),
                () -> assertEquals(role, response.getRole()),
                () -> assertEquals(user, response.getUser())
        );
    }

    @Test
    @DisplayName("Test Token-only Constructor - Should set default message")
    void testTokenConstructor() {
        // Act
        AuthResponseDTO response = new AuthResponseDTO("simple-token");

        // Assert
        assertAll("Verify token constructor defaults",
                () -> assertEquals("simple-token", response.getToken()),
                () -> assertEquals("Login successful!", response.getMessage())
        );
    }

    @Test
    @DisplayName("Test Token and Message Constructor - Should map both")
    void testTokenMessageConstructor() {
        // Act
        AuthResponseDTO response = new AuthResponseDTO("token", "custom message");

        // Assert
        assertEquals("token", response.getToken());
        assertEquals("custom message", response.getMessage());
    }

    @Test
    @DisplayName("Test Setters and Getters - Should update fields correctly")
    void testGettersAndSetters() {
        // Arrange
        AuthResponseDTO response = new AuthResponseDTO();
        UserDTO user = new UserDTO();

        // Act
        response.setToken("new-token");
        response.setMessage("updated");
        response.setRole("USER");
        response.setUser(user);

        // Assert
        assertAll("Verify getters and setters",
                () -> assertEquals("new-token", response.getToken()),
                () -> assertEquals("updated", response.getMessage()),
                () -> assertEquals("USER", response.getRole()),
                () -> assertEquals(user, response.getUser())
        );
    }

    @Test
    @DisplayName("Test Default Constructor - Should initialize with nulls")
    void testDefaultConstructor() {
        AuthResponseDTO response = new AuthResponseDTO();
        assertNull(response.getToken());
        assertNull(response.getUser());
    }
}