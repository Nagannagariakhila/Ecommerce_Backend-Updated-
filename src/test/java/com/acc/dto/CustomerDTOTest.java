package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerDTOTest {

    @Test
    @DisplayName("Test CustomerDTO Getters and Setters - Should maintain CH00 format and composition")
    void testGettersAndSetters() {
        // Arrange
        final CustomerDTO customer = new CustomerDTO();

        // Testing with a single digit ID to verify the "00" padding
        final Long testId = 5L;
        final String expectedCode = String.format("CH%03d", testId); // Produces "CH005"

        final UserDTO expectedUser = new UserDTO();
        final ProfileDTO expectedProfile = new ProfileDTO();

        // Act
        customer.setCustomerCode(expectedCode);
        customer.setUserDetails(expectedUser);
        customer.setProfileDetails(expectedProfile);

        // Assert
        assertAll("Verify CustomerDTO fields and nested objects",
                () -> assertEquals("CH005", customer.getCustomerCode(), "Customer code must follow CH00x format"),
                () -> assertSame(expectedUser, customer.getUserDetails(), "User details reference should be maintained"),
                () -> assertSame(expectedProfile, customer.getProfileDetails(), "Profile details reference should be maintained")
        );
    }

    @Test
    @DisplayName("Test CustomerDTO with High ID - Should handle 3-digit IDs correctly")
    void testCustomerCodeWithHighId() {
        final CustomerDTO customer = new CustomerDTO();
        // For ID 122, it should be CH122 (no leading zeros needed beyond 3 digits total)
        final String code = String.format("CH%03d", 122L);

        customer.setCustomerCode(code);

        assertEquals("CH122", customer.getCustomerCode(), "The code should be CH122 for ID 122");
    }

    @Test
    @DisplayName("Test CustomerDTO Default State - Should initialize with nulls")
    void testDefaultConstructor() {
        // Act
        final CustomerDTO customer = new CustomerDTO();

        // Assert
        assertAll("Verify initial state",
                () -> assertNull(customer.getCustomerCode(), "Initial code should be null"),
                () -> assertNull(customer.getUserDetails(), "Initial user details should be null"),
                () -> assertNull(customer.getProfileDetails(), "Initial profile details should be null")
        );
    }
}