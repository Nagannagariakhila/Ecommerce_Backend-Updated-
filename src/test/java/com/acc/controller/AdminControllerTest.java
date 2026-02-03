package com.acc.controller;

import com.acc.config.TestGlobalConfig;
import com.acc.dto.AdminDTO;

import com.acc.dto.UserDTO;

import com.acc.service.AdminService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@Import(TestGlobalConfig.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @Autowired
    private ObjectMapper objectMapper;

    private AdminDTO adminDTO;
    private UserDTO loginDTO;

    @BeforeEach
    void setUp() {
        // Matches your actual AdminDTO fields
        adminDTO = new AdminDTO();
        adminDTO.setId(1L);
        adminDTO.setUserName("adminUser");
        adminDTO.setEmail("admin@acc.com");
        adminDTO.setPassword("securePass");

        loginDTO = new UserDTO();
        loginDTO.setEmail("admin@acc.com");
        loginDTO.setPassword("securePass");
    }

    @Test
    @DisplayName("POST /register - Success (201)")
    @WithMockUser
    void registerAdmin_Success() throws Exception {
        when(adminService.registerAdmin(any(AdminDTO.class))).thenReturn(adminDTO);

        mockMvc.perform(post("/api/admin/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("adminUser"))
                .andExpect(jsonPath("$.email").value("admin@acc.com"));
    }

    @Test
    @DisplayName("POST /login - Unauthorized (401)")
    @WithMockUser
    void loginAdmin_Unauthorized() throws Exception {
        // Mocking AuthenticationException branch
        when(adminService.loginAdmin(any(UserDTO.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/api/admin/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password."));
    }

    // ... rest of the generic error tests remain the same as previous response
}