package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {

    private Address address;
    private Profile profile;

    @BeforeEach
    void setUp() {
        address = new Address();
        profile = new Profile();
        profile.setId(10L);
    }

    @Test
    @DisplayName("Should verify all Getters and Setters work correctly")
    void testGettersAndSetters() {
        address.setId(1L);
        address.setStreet("123 Main St");
        address.setCity("Pune");
        address.setState("Maharashtra");
        address.setCountry("India");
        address.setZipCode("411001");
        address.setType("HOME");
        address.setProfile(profile);
        address.setActive(false);

        assertEquals(1L, address.getId());
        assertEquals("123 Main St", address.getStreet());
        assertEquals("Pune", address.getCity());
        assertEquals("Maharashtra", address.getState());
        assertEquals("India", address.getCountry());
        assertEquals("411001", address.getZipCode());
        assertEquals("HOME", address.getType());
        assertEquals(profile, address.getProfile());
        assertFalse(address.isActive());
    }

    @Test
    @DisplayName("Should verify default active status is true")
    void testDefaultActiveStatus() {
        assertTrue(address.isActive(), "New address should be active by default");
    }

    @Test
    @DisplayName("Should verify equals and hashCode based on ID")
    void testEqualsAndHashCode() {
        Address addr1 = new Address();
        addr1.setId(1L);

        Address addr2 = new Address();
        addr2.setId(1L);

        Address addr3 = new Address();
        addr3.setId(2L);

        // Standard checks
        assertEquals(addr1, addr2);
        assertNotEquals(addr1, addr3);
        assertNotEquals(null, addr1);
        assertEquals(addr1, addr1);
        assertNotEquals("NotAnAddress", addr1);

        assertEquals(addr1.hashCode(), addr2.hashCode());
        assertNotEquals(addr1.hashCode(), addr3.hashCode());
    }

    @Test
    @DisplayName("Should verify toString contains key fields")
    void testToString() {
        address.setId(1L);
        address.setCity("Mumbai");
        address.setStreet("Marine Drive");
        address.setZipCode("400001");

        String result = address.toString();

        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("city='Mumbai'"));
        assertTrue(result.contains("street='Marine Drive'"));
        assertTrue(result.contains("zipCode='400001'"));
    }
}