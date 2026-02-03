package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressDTOTest {

    @Test
    @DisplayName("Test AddressDTO Getters and Setters - Should maintain data integrity")
    void testGettersAndSetters() {
        // Arrange
        AddressDTO address = new AddressDTO();

        Long id = 1L;
        String street = "123 Tech Lane";
        String city = "Noida";
        String state = "UP";
        String country = "India";
        String zipCode = "201301";
        String type = "HOME";
        Long profileId = 100L;
        boolean active = true;

        // Act
        address.setId(id);
        address.setStreet(street);
        address.setCity(city);
        address.setState(state);
        address.setCountry(country);
        address.setZipCode(zipCode);
        address.setType(type);
        address.setProfileId(profileId);
        address.setActive(active);

        // Assert
        assertAll("AddressDTO Property Verification",
                () -> assertEquals(id, address.getId()),
                () -> assertEquals(street, address.getStreet()),
                () -> assertEquals(city, address.getCity()),
                () -> assertEquals(state, address.getState()),
                () -> assertEquals(country, address.getCountry()),
                () -> assertEquals(zipCode, address.getZipCode()),
                () -> assertEquals(type, address.getType()),
                () -> assertEquals(profileId, address.getProfileId()),
                () -> assertTrue(address.isActive(), "Active flag should be true")
        );
    }

    @Test
    @DisplayName("Test AddressDTO Default State - Should initialize with defaults")
    void testDefaultValues() {
        AddressDTO address = new AddressDTO();

        assertAll("Default State Verification",
                () -> assertNull(address.getId()),
                () -> assertNull(address.getCity()),
                () -> assertFalse(address.isActive(), "Boolean primitive should default to false")
        );
    }

    @Test
    @DisplayName("Test Toggle Active Status - Should handle boolean changes")
    void testActiveToggle() {
        AddressDTO address = new AddressDTO();

        address.setActive(true);
        assertTrue(address.isActive());

        address.setActive(false);
        assertFalse(address.isActive());
    }
}