package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SuperAdminTest {

    private SuperAdmin superAdmin;

    @BeforeEach
    void setUp() {
        superAdmin = new SuperAdmin();
    }

    @Test
    @DisplayName("Should verify inheritance of properties from User base class")
    void testInheritedProperties() {
        superAdmin.setId(1L);
        superAdmin.setUsername("super_root");
        superAdmin.setEmail("admin@acc.com");
        superAdmin.setPassword("secure_pass");

        assertAll("SuperAdmin inherited properties",
                () -> assertEquals(1L, superAdmin.getId()),
                () -> assertEquals("super_root", superAdmin.getUsername()),
                () -> assertEquals("admin@acc.com", superAdmin.getEmail()),
                () -> assertEquals("secure_pass", superAdmin.getPassword())
        );
    }

    @Test
    @DisplayName("Should handle role associations inherited from User")
    void testRoleInheritance() {
        Role superRole = new Role("SUPER_ADMIN");
        superAdmin.setRoles(Set.of(superRole));

        assertNotNull(superAdmin.getRoles());
        assertTrue(superAdmin.getRoles().contains(superRole));
        assertEquals(1, superAdmin.getRoles().size());
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        SuperAdmin newAdmin = new SuperAdmin();
        assertNotNull(newAdmin, "JPA requires a non-null instance via default constructor");
    }

    @Test
    @DisplayName("Should verify type identity")
    void testTypeIdentity() {
        assertTrue(superAdmin instanceof User, "SuperAdmin must inherit from User");
    }
}