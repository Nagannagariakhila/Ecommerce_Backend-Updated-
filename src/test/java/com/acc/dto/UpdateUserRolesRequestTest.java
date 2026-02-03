package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UpdateUserRolesRequestTest {

    @Test
    @DisplayName("Test Parameterized Constructor - Should map identifier and roles")
    void testParameterizedConstructor() {
        // Arrange
        String identifier = "user@example.com";
        Set<String> roles = new HashSet<>();
        roles.add("ROLE_USER");
        roles.add("ROLE_ADMIN");

        // Act
        UpdateUserRolesRequest request = new UpdateUserRolesRequest(identifier, roles);

        // Assert
        assertAll("Verify constructor mapping",
                () -> assertEquals(identifier, request.getIdentifier()),
                () -> assertEquals(roles, request.getRoles()),
                () -> assertEquals(2, request.getRoles().size())
        );
    }

    @Test
    @DisplayName("Test Setters and Getters - Should update and retrieve values accurately")
    void testGettersAndSetters() {
        // Arrange
        UpdateUserRolesRequest request = new UpdateUserRolesRequest();
        String identifier = "admin_01";
        Set<String> roles = new HashSet<>();
        roles.add("MODERATOR");

        // Act
        request.setIdentifier(identifier);
        request.setRoles(roles);

        // Assert
        assertAll("Verify property updates",
                () -> assertEquals(identifier, request.getIdentifier()),
                () -> assertEquals(roles, request.getRoles())
        );
    }

    @Test
    @DisplayName("Test toString() - Should return formatted string containing field values")
    void testToString() {
        // Arrange
        String identifier = "test-id";
        Set<String> roles = new HashSet<>();
        roles.add("GUEST");
        UpdateUserRolesRequest request = new UpdateUserRolesRequest(identifier, roles);

        // Act
        String result = request.toString();

        // Assert
        assertAll("Verify toString content",
                () -> assertTrue(result.contains("identifier='test-id'")),
                () -> assertTrue(result.contains("roles=[GUEST]")),
                () -> assertTrue(result.contains("UpdateUserRolesRequest"))
        );
    }

    @Test
    @DisplayName("Test Default Constructor - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        UpdateUserRolesRequest request = new UpdateUserRolesRequest();

        // Assert
        assertNull(request.getIdentifier());
        assertNull(request.getRoles());
    }
}