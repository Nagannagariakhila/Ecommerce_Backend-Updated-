package com.acc.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    @DisplayName("Should verify Customer inherits from User")
    void testCustomerInheritance() {
        Customer customer = new Customer();

        assertTrue(customer instanceof User, "Customer must be a subclass of User");

        final Long testId = 1L;
        final String testUsername = "test_user";

        customer.setId(testId);
        customer.setUsername(testUsername);

        assertAll("Verify inherited user fields",
                () -> assertEquals(testId, customer.getId()),
                () -> assertEquals(testUsername, customer.getUsername())
        );
    }

    @Test
    @DisplayName("Should verify Customer code getters and setters with CH format")
    void testCustomerCode() {
        Customer customer = new Customer();
        // Updated to reflect the desired CH format (e.g., CH122 for ID 122)
        final String code = "CH122";
        customer.setCustomerCode(code);

        assertEquals(code, customer.getCustomerCode(), "The customer code should match the assigned CH format");
    }

    @Test
    @DisplayName("Should synchronize bidirectional One-to-One relationship with Profile")
    void testSetProfileSynchronization() {
        Customer customer = new Customer();
        Profile profile = new Profile();
        profile.setId(10L);

        // Scenario 1: Setting a new profile
        customer.setProfile(profile);

        assertAll("Initial synchronization",
                () -> assertSame(profile, customer.getProfile(), "Profile reference should match"),
                () -> assertSame(customer, profile.getCustomer(), "Back-reference in Profile should be set automatically")
        );

        // Scenario 2: Replacing with a different profile
        Profile newProfile = new Profile();
        newProfile.setId(20L);
        customer.setProfile(newProfile);

        assertAll("Profile replacement synchronization",
                () -> assertSame(newProfile, customer.getProfile(), "Should update to new profile"),
                () -> assertSame(customer, newProfile.getCustomer(), "New profile should point to customer"),
                () -> assertNull(profile.getCustomer(), "Old profile reference should be cleared")
        );

        // Scenario 3: Setting profile to null
        customer.setProfile(null);
        assertAll("Nullification synchronization",
                () -> assertNull(customer.getProfile(), "Customer profile should be null"),
                () -> assertNull(newProfile.getCustomer(), "Profile customer reference should be cleared")
        );
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        Customer customer = new Customer();
        assertNotNull(customer, "Entity instance should not be null upon instantiation");
    }
}