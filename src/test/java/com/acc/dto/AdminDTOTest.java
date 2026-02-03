package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminDTOTest {

    @Test
    @DisplayName("Test AdminDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        AdminDTO admin = new AdminDTO();

        Long id = 500L;
        String email = "admin@ecommerce.com";
        String password = "securePassword123";
        String userName = "SuperAdmin";

        // Act
        admin.setId(id);
        admin.setEmail(email);
        admin.setPassword(password);
        admin.setUserName(userName);

        // Assert
        assertAll("AdminDTO Property Verification",
                () -> assertEquals(id, admin.getId(), "ID should match"),
                () -> assertEquals(email, admin.getEmail(), "Email should match"),
                () -> assertEquals(password, admin.getPassword(), "Password should match"),
                () -> assertEquals(userName, admin.getUserName(), "Username should match")
        );
    }

    @Test
    @DisplayName("Test AdminDTO Default State - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        AdminDTO admin = new AdminDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(admin.getId()),
                () -> assertNull(admin.getEmail()),
                () -> assertNull(admin.getPassword()),
                () -> assertNull(admin.getUserName())
        );
    }
}