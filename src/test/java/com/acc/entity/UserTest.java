package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    @DisplayName("Should verify All-Args Constructor and Getters/Setters")
    void testConstructorAndAccessors() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role("ROLE_USER"));

        User testUser = new User("jdoe", "jdoe@acc.com", "securePass", roles);
        testUser.setId(10L);

        assertAll("User properties",
                () -> assertEquals(10L, testUser.getId()),
                () -> assertEquals("jdoe", testUser.getUsername()),
                () -> assertEquals("jdoe@acc.com", testUser.getEmail()),
                () -> assertEquals("securePass", testUser.getPassword()),
                () -> assertEquals(roles, testUser.getRoles())
        );
    }

    @Test
    @DisplayName("Should manage Roles correctly using addRole")
    void testAddRole() {
        Role adminRole = new Role("ROLE_ADMIN");

        user.addRole(adminRole);

        assertTrue(user.getRoles().contains(adminRole));
        assertEquals(1, user.getRoles().size());

        // Ensure Set prevents duplicates (SonarQube best practice for ManyToMany)
        user.addRole(adminRole);
        assertEquals(1, user.getRoles().size(), "Should not allow duplicate roles in the Set");
    }

    @Test
    @DisplayName("Should handle manual Role set")
    void testSetRoles() {
        Set<Role> roles = new HashSet<>();
        roles.add(new Role("ROLE_MODERATOR"));

        user.setRoles(roles);
        assertEquals(roles, user.getRoles());
    }

    @Test
    @DisplayName("Should verify default constructor exists for JPA")
    void testDefaultConstructor() {
        User newUser = new User();
        assertNotNull(newUser, "JPA requires a non-null instance via default constructor");
        assertNotNull(newUser.getRoles(), "HashSet should be initialized by default");
    }

    @Test
    @DisplayName("Should verify toString contains pertinent info but avoids sensitive data")
    void testToString() {
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@acc.com");
        user.setPassword("secret"); // Sensitive data

        String result = user.toString();

        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("username='testuser'"));
        assertTrue(result.contains("email='test@acc.com'"));

        // SonarQube/Security Check: Verify password is NOT in toString
        assertFalse(result.contains("password"), "toString should never include sensitive fields like passwords");
    }
}