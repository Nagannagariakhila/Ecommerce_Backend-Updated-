package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.AuthResponseDTO;
import com.acc.dto.UpdateUserRolesRequest;
import com.acc.dto.UserDTO;
import com.acc.entity.Role;
import com.acc.entity.SuperAdmin;
import com.acc.repository.RoleRepository;
import com.acc.repository.UserRepository;
import com.acc.service.AuthService;
import com.acc.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SuperAdminController.class)
@Import(GlobalExceptionHandler.class)
class SuperAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private AuthService authService;

    @MockBean
    private RoleRepository roleRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TEST_EMAIL = "admin@acc.com";
    private static final String TEST_ROLE = "ROLE_SUPER_ADMIN";
    private static final String JWT_TOKEN = "jwt-token";

    @Test
    @DisplayName("POST /api/superadmin/register - Success (200)")
    @WithMockUser
    void register_Success() throws Exception {
        SuperAdmin admin = new SuperAdmin();
        admin.setEmail(TEST_EMAIL);
        admin.setPassword("password123");

        Role role = new Role();
        role.setName(TEST_ROLE);

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(roleRepository.findByName(TEST_ROLE)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_pass");

        mockMvc.perform(post("/api/superadmin/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string("Super Admin registered. OTP sent to email."));

        verify(authService, times(1)).generateAndSendOtp(TEST_EMAIL);
    }

    @Test
    @DisplayName("POST /api/superadmin/register - Conflict (409)")
    @WithMockUser
    void register_Conflict() throws Exception {
        SuperAdmin admin = new SuperAdmin();
        admin.setEmail(TEST_EMAIL);

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(new SuperAdmin()));

        mockMvc.perform(post("/api/superadmin/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(admin)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Email already registered"));
    }

    @Test
    @DisplayName("POST /api/superadmin/login - Success (200)")
    @WithMockUser
    void login_Success() throws Exception {
        AuthResponseDTO response = new AuthResponseDTO(JWT_TOKEN, "Login successful!");
        when(authService.verifyOtp(TEST_EMAIL, "123456")).thenReturn(response);

        mockMvc.perform(post("/api/superadmin/login")
                        .param("email", TEST_EMAIL)
                        .param("otp", "123456")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(JWT_TOKEN))
                .andExpect(jsonPath("$.message").value("Login successful!"));
    }

    @Test
    @DisplayName("GET /api/superadmin/dashboard - Success for Authorized User")
    @WithMockUser(authorities = TEST_ROLE)
    void dashboard_Success() throws Exception {
        mockMvc.perform(get("/api/superadmin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Management Dashboard")));
    }

    @Test
    @DisplayName("PUT /api/superadmin/users/roles - Success (200)")
    @WithMockUser(authorities = "ROLE_ADMIN")
    void updateRoles_Success() throws Exception {
        UpdateUserRolesRequest request = new UpdateUserRolesRequest();
        request.setIdentifier(TEST_EMAIL);
        request.setRoles(Set.of("ROLE_USER"));

        UserDTO userDTO = new UserDTO();
        userDTO.setEmail(TEST_EMAIL);

        when(userService.updateUserRoles(anyString(), anySet())).thenReturn(userDTO);

        mockMvc.perform(put("/api/superadmin/users/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(TEST_EMAIL));
    }

    @Test
    @DisplayName("PUT /api/superadmin/users/roles - Service Exception (400)")
    @WithMockUser(authorities = TEST_ROLE)
    void updateRoles_BadRequest() throws Exception {
        UpdateUserRolesRequest request = new UpdateUserRolesRequest();
        request.setIdentifier("invalid_user");

        when(userService.updateUserRoles(any(), any())).thenThrow(new IllegalArgumentException("Invalid role"));

        mockMvc.perform(put("/api/superadmin/users/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid role"));
    }

    @Test
    @DisplayName("GET /api/superadmin/users - Success (200)")
    @WithMockUser(authorities = TEST_ROLE)
    void getAllUsers_Success() throws Exception {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/superadmin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}