package com.acc.controller;

import com.acc.config.TestGlobalConfig;
import com.acc.dto.AuthRequestDTO;
import com.acc.dto.AuthResponseDTO;
import com.acc.dto.UserDTO;
import com.acc.entity.User;
import com.acc.service.AuthService;
import com.acc.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(TestGlobalConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDTO userDto;
    private AuthRequestDTO authRequest;

    @BeforeEach
    void setUp() {
        userDto = new UserDTO();
        userDto.setUsername("testuser");
        userDto.setEmail("test@acc.com");
        userDto.setPassword("password123");

        authRequest = new AuthRequestDTO();
        authRequest.setEmail("test@acc.com");
        authRequest.setPassword("password123");
    }

    @Test
    @DisplayName("POST /register - Success (201)")
    @WithMockUser
    void registerUser_Success() throws Exception {
        User savedUser = new User();
        savedUser.setId(101L);
        savedUser.setUsername("testuser");

        when(userService.save(any(UserDTO.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated());

        verify(userService, times(1)).save(any(UserDTO.class));
    }

    @Test
    @DisplayName("POST /register - Conflict (409)")
    @WithMockUser
    void registerUser_Conflict() throws Exception {
        when(userService.save(any(UserDTO.class))).thenThrow(new DataIntegrityViolationException("Duplicate"));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /login - Success, OTP Sent")
    @WithMockUser
    void loginUser_Success() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        doNothing().when(authService).generateAndSendOtp(anyString());

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /login - Unauthorized (401)")
    @WithMockUser
    void loginUser_BadCredentials() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid password"));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /otp/verify - Success Returns Token")
    @WithMockUser
    void verifyOtp_Success() throws Exception {
        AuthResponseDTO response = new AuthResponseDTO();
        response.setToken("mock-jwt-token");
        response.setMessage("Success");

        when(authService.verifyOtp(anyString(), anyString())).thenReturn(response);

        Map<String, String> otpRequest = new HashMap<>();
        otpRequest.put("email", "test@acc.com");
        otpRequest.put("otp", "123456");

        mockMvc.perform(post("/api/auth/otp/verify")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(otpRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}