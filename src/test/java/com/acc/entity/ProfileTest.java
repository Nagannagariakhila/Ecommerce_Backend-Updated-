package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfileTest {

    private Profile profile;

    @BeforeEach
    void setUp() {
        profile = new Profile();
    }

    @Test
    @DisplayName("Should verify All-Args Constructor and Getters/Setters")
    void testConstructorAndAccessors() {
        Profile p = new Profile("John", "Doe", "1234567890", "john@acc.com");
        p.setId(10L);
        assertAll("Profile properties",
                () -> assertEquals(10L, p.getId()),
                () -> assertEquals("John", p.getFirstName()),
                () -> assertEquals("Doe", p.getLastName()),
                () -> assertEquals("1234567890", p.getPhoneNumber()),
                () -> assertEquals("john@acc.com", p.getEmail())
        );
    }

    @Test
    @DisplayName("Should maintain bidirectional One-to-Many relationship with Address")
    void testAddRemoveAddress() {
        Address address = new Address();
        address.setId(1L);


        profile.addAddress(address);
        assertEquals(1, profile.getAddresses().size());
        assertEquals(profile, address.getProfile());
        profile.addAddress(address);
        assertEquals(1, profile.getAddresses().size(), "Should not add the same address twice");
        profile.removeAddress(address);
        assertEquals(0, profile.getAddresses().size());
        assertNull(address.getProfile());
    }

    @Test
    @DisplayName("Should correctly synchronize bulk address list update")
    void testSetAddresses() {
        Address addr1 = new Address();
        addr1.setId(101L);
        Address addr2 = new Address();
        addr2.setId(102L);

        List<Address> newList = new ArrayList<>();
        newList.add(addr1);
        newList.add(addr2);

        profile.setAddresses(newList);
        assertEquals(2, profile.getAddresses().size());
        assertEquals(profile, addr1.getProfile());
        assertEquals(profile, addr2.getProfile());
        profile.setAddresses(null);
        assertEquals(0, profile.getAddresses().size());
    }

    @Test
    @DisplayName("Should verify One-to-One relationship with Customer")
    void testCustomerRelationship() {
        Customer customer = new Customer();
        customer.setId(55L);

        profile.setCustomer(customer);
        assertEquals(customer, profile.getCustomer());
    }

    @Test
    @DisplayName("Should verify equals and hashCode based on ID")
    void testEqualsAndHashCode() {
        Profile p1 = new Profile();
        p1.setId(1L);
        Profile p2 = new Profile();
        p2.setId(1L);
        Profile p3 = new Profile();
        p3.setId(2L);
        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
        assertNotEquals(null, p1);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    @DisplayName("Should verify toString contains pertinent info but avoids recursion")
    void testToString() {
        profile.setId(1L);
        profile.setFirstName("Jane");
        String result = profile.toString();

        assertAll("ToString content",
                () -> assertTrue(result.contains("id=1")),
                () -> assertTrue(result.contains("firstName='Jane'")),
                () -> assertFalse(result.contains("customer="), "ToString should exclude related entities to prevent recursion")
        );
    }
}