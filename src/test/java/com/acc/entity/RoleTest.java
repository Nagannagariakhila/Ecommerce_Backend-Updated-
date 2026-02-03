package com.acc.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    private Role role;

    @BeforeEach
    void setUp() {
        role = new Role();
    }

    @Test
    @DisplayName("Should verify constructors and basic accessors")
    void testConstructorsAndAccessors() {
        Role adminRole = new Role("ADMIN");
        adminRole.setId(1L);

        assertEquals(1L, adminRole.getId());
        assertEquals("ADMIN", adminRole.getName());

        role.setId(2L);
        role.setName("USER");
        assertEquals(2L, role.getId());
        assertEquals("USER", role.getName());
    }

    @ParameterizedTest
    @DisplayName("Should verify getAuthority logic for ROLE_ prefix")
    @CsvSource({
            "ADMIN, ROLE_ADMIN",
            "ROLE_USER, ROLE_USER",
            ", " // Tests null name
    })
    void testGetAuthority(String inputName, String expectedAuthority) {
        role.setName(inputName);
        assertEquals(expectedAuthority, role.getAuthority());
    }

    @Test
    @DisplayName("Should verify equals and hashCode contract")
    void testEqualsAndHashCode() {
        Role role1 = new Role("ADMIN");
        role1.setId(1L);

        Role role2 = new Role("ADMIN");
        role2.setId(1L);

        Role role3 = new Role("USER");
        role3.setId(2L);

        assertAll("Equality Contract",
                () -> assertEquals(role1, role2, "Roles with same ID and name should be equal"),
                () -> assertNotEquals(role1, role3, "Roles with different ID/name should not be equal"),
                () -> assertNotEquals(null, role1),
                () -> assertEquals(role1.hashCode(), role2.hashCode())
        );
    }

    @Test
    @DisplayName("Should verify toString output")
    void testToString() {
        role.setId(1L);
        role.setName("MODERATOR");
        String result = role.toString();

        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("name='MODERATOR'"));
    }

    @Test
    @DisplayName("Should return null authority when name is null")
    void testGetAuthorityNullName() {
        role.setName(null);
        assertNull(role.getAuthority());
    }
}