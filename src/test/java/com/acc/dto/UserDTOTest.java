package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class UserDTOTest {

    @Test
    @DisplayName("Test Registration Constructor - Should map core identity fields")
    void testRegistrationConstructor() {
        final String username = "tester";
        final String password = "password123";
        final String email = "test@acc.com";

        final UserDTO user = new UserDTO(username, password, email);

        assertAll("Verify registration fields",
                () -> assertEquals(username, user.getUsername()),
                () -> assertEquals(password, user.getPassword()),
                () -> assertEquals(email, user.getEmail())
        );
    }

    @Test
    @DisplayName("Test Setters and Getters - Personal and Address Details")
    void testPersonalAndAddressDetails() {
        final UserDTO user = new UserDTO();
        final String city = "Mumbai";
        final String phone = "1234567890";

        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPhoneNumber(phone);
        user.setCity(city);
        user.setCountry("India");

        assertAll("Verify expanded fields",
                () -> assertEquals("John", user.getFirstName()),
                () -> assertEquals("Doe", user.getLastName()),
                () -> assertEquals(phone, user.getPhoneNumber()),
                () -> assertEquals(city, user.getCity()),
                () -> assertEquals("India", user.getCountry())
        );
    }

    @Test
    @DisplayName("Test Role Management - Should ensure unmodifiable set and filtering")
    void testRoleManagement() {
        final UserDTO user = new UserDTO();
        final String role = "ROLE_CUSTOMER";

        user.addRole(role);
        user.addRole(null);
        user.addRole("  ");

        // Fix for SonarQube: Extract the unmodifiable set first
        final Set<String> rolesView = user.getRoles();

        assertAll("Verify roles logic",
                () -> assertEquals(1, rolesView.size()),
                () -> assertTrue(rolesView.contains(role)),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> rolesView.add("HACKER"),
                        "Lambda should only contain the specific call that throws the exception")
        );
    }

    @Test
    @DisplayName("Test setRoles with Null - Should initialize empty set")
    void testSetRolesNullSafety() {
        final UserDTO user = new UserDTO();

        user.setRoles(null);

        assertAll("Verify null safety",
                () -> assertNotNull(user.getRoles(), "Roles should be an empty set even if null is passed"),
                () -> assertTrue(user.getRoles().isEmpty())
        );
    }

    @Test
    @DisplayName("Test toString - Should exclude password for security")
    void testToStringSecurity() {
        final UserDTO user = new UserDTO("john_doe", "secret_pass", "john@test.com");
        user.setId(10L);

        final String result = user.toString();

        assertAll("Verify toString content",
                () -> assertTrue(result.contains("john_doe")),
                () -> assertTrue(result.contains("id=10")),
                () -> assertFalse(result.contains("secret_pass"), "Password must never be in toString")
        );
    }

    @Test
    @DisplayName("Test Default Constructor and ID")
    void testDefaultConstructor() {
        final UserDTO user = new UserDTO();
        final Long testId = 500L;
        user.setId(testId);

        assertAll("Default state",
                () -> assertNotNull(user.getRoles()),
                () -> assertEquals(testId, user.getId())
        );
    }
}