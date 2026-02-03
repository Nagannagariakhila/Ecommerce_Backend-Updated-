package com.acc.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {

    @Test
    @DisplayName("Should verify Admin is an instance of User and inherits its properties")
    void testAdminInheritance() {
        Admin admin = new Admin();

        // Test inheritance identity
        assertTrue(admin instanceof User, "Admin should be a subclass of User");

        // Test inherited setters and getters (from User class)
        admin.setId(10L);
        admin.setUsername("admin_user");
        admin.setEmail("admin@acc.com");
        admin.setPassword("securePass");

        assertEquals(10L, admin.getId());
        assertEquals("admin_user", admin.getUsername());
        assertEquals("admin@acc.com", admin.getEmail());
        assertEquals("securePass", admin.getPassword());
    }

    @Test
    @DisplayName("Should verify Admin constructor initializes properly")
    void testAdminConstructor() {
        Admin admin = new Admin();
        assertNotNull(admin, "Admin object should be successfully instantiated");
    }

    @Test
    @DisplayName("Should verify type-specific behavior for Admin in collections")
    void testAdminInUserCollection() {
        User user = new User();
        user.setId(1L);

        Admin admin = new Admin();
        admin.setId(2L);

        // Verify they are distinct objects but share the same base type
        assertNotEquals(user, admin);
        assertNotSame(user, admin);
    }
}