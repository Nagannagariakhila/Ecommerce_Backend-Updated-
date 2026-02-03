package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.UserDTO;
import com.acc.entity.User;
import com.acc.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@Import({GlobalExceptionHandler.class, UserControllerTest.SecurityTestConfig.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;
    @EnableMethodSecurity
    static class SecurityTestConfig {}

    private static final String TEST_EMAIL = "test@example.com";

    @Test
    @DisplayName("POST /api/users/register - Success (201)")
    @WithMockUser
    void registerUser_Success() throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail(TEST_EMAIL);
        userDTO.setPassword("Password@123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(TEST_EMAIL);

        when(userService.save(any(UserDTO.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/users - Success for Super Admin (200)")
    @WithMockUser(authorities = "ROLE_SUPER_ADMIN")
    void getAllUsers_Success() throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail(TEST_EMAIL);

        when(userService.getAllUsers()).thenReturn(Collections.singletonList(userDTO));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value(TEST_EMAIL));
    }

    @Test
    @DisplayName("GET /api/users - Forbidden for regular User (403)")
    @WithMockUser(authorities = "ROLE_USER")
    void getAllUsers_Forbidden() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }
}