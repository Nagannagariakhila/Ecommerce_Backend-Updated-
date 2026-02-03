package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfileDTOTest {

    @Test
    @DisplayName("Test ProfileDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        ProfileDTO profile = new ProfileDTO();

        Long id = 1L;
        String firstName = "John";
        String lastName = "Doe";
        String phoneNumber = "9876543210";
        String email = "john.doe@example.com";
        Long customerId = 101L;

        // Mocking the list of addresses
        List<AddressDTO> addresses = new ArrayList<>();
        addresses.add(new AddressDTO());

        // Act
        profile.setId(id);
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setPhoneNumber(phoneNumber);
        profile.setEmail(email);
        profile.setCustomerId(customerId);
        profile.setAddresses(addresses);

        // Assert
        assertAll("ProfileDTO Property Verification",
                () -> assertEquals(id, profile.getId(), "ID should match"),
                () -> assertEquals(firstName, profile.getFirstName(), "First name should match"),
                () -> assertEquals(lastName, profile.getLastName(), "Last name should match"),
                () -> assertEquals(phoneNumber, profile.getPhoneNumber(), "Phone number should match"),
                () -> assertEquals(email, profile.getEmail(), "Email should match"),
                () -> assertEquals(customerId, profile.getCustomerId(), "Customer ID should match"),
                () -> assertEquals(addresses, profile.getAddresses(), "Address list reference should match"),
                () -> assertEquals(1, profile.getAddresses().size(), "Address list size should match")
        );
    }

    @Test
    @DisplayName("Test ProfileDTO Default State - Should initialize with nulls")
    void testDefaultState() {
        // Act
        ProfileDTO profile = new ProfileDTO();

        // Assert
        assertAll("Initial State Verification",
                () -> assertNull(profile.getId()),
                () -> assertNull(profile.getFirstName()),
                () -> assertNull(profile.getLastName()),
                () -> assertNull(profile.getAddresses(), "Addresses list should be null by default")
        );
    }
}