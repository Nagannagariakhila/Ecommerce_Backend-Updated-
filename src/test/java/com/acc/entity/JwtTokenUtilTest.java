package com.acc.entity;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class JwtTokenUtilTest {

    private JwtTokenUtil jwtTokenUtil;


    private final String rawSecret = Base64.getEncoder().encodeToString(
            Keys.secretKeyFor(SignatureAlgorithm.HS512).getEncoded());

    private final long expirationMs = 3600000;

    @BeforeEach
    void setUp() {
        jwtTokenUtil = new JwtTokenUtil(rawSecret);
        ReflectionTestUtils.setField(jwtTokenUtil, "jwtExpirationMs", expirationMs);
    }

    @Test
    @DisplayName("Should generate token from User entity with Set of Roles")
    void testGenerateTokenFromUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@acc.com");

        Role role = new Role();
        role.setName("ROLE_USER");


        user.setRoles(Set.of(role));

        String token = jwtTokenUtil.generateToken(user);

        assertNotNull(token);
        assertEquals("test@acc.com", jwtTokenUtil.getUsernameFromToken(token));


        List<?> roles = jwtTokenUtil.getClaimFromToken(token, c -> c.get("roles", List.class));
        assertTrue(roles.contains("ROLE_USER"));
    }

    @Test
    @DisplayName("Should validate token against UserDetails")
    void testValidateToken() {
        UserDetails userDetails = Mockito.mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("test@acc.com");


        User user = new User();
        user.setEmail("test@acc.com");
        user.setRoles(Collections.emptySet());

        String token = jwtTokenUtil.generateToken(user);

        assertTrue(jwtTokenUtil.validateToken(token, userDetails));
    }

    @Test
    @DisplayName("Should throw ExpiredJwtException when token is expired")
    void testIsTokenExpired() {
        ReflectionTestUtils.setField(jwtTokenUtil, "jwtExpirationMs", -1000L);
        User user = new User();
        user.setEmail("expired@acc.com");
        user.setRoles(Collections.emptySet());
        String token = jwtTokenUtil.generateToken(user);

        UserDetails userDetails = Mockito.mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("expired@acc.com");
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> {
            jwtTokenUtil.validateToken(token, userDetails);
        }, "Should throw ExpiredJwtException for an expired token");
    }}