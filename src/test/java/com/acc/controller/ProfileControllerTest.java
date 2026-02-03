package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.ProfileDTO;
import com.acc.service.ProfileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
@Import(GlobalExceptionHandler.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileService profileService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private ProfileDTO profileDTO;
    private static final Long TEST_ID = 1L;

    @BeforeEach
    void setUp() {
        profileDTO = new ProfileDTO();
        profileDTO.setId(TEST_ID);
    }

    @Test
    @DisplayName("POST /api/profiles - Success (201)")
    @WithMockUser
    void createProfile_Success() throws Exception {
        when(profileService.saveProfile(any(ProfileDTO.class))).thenReturn(profileDTO);

        mockMvc.perform(post("/api/profiles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(TEST_ID));

        verify(profileService, times(1)).saveProfile(any(ProfileDTO.class));
    }

    @Test
    @DisplayName("PUT /api/profiles/{id} - Success (200)")
    @WithMockUser
    void updateProfile_Success() throws Exception {
        when(profileService.updateProfile(eq(TEST_ID), any(ProfileDTO.class))).thenReturn(profileDTO);

        mockMvc.perform(put("/api/profiles/{id}", TEST_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    @Test
    @DisplayName("GET /api/profiles/{id} - Success (200)")
    @WithMockUser
    void getProfileById_Success() throws Exception {
        when(profileService.getProfileById(TEST_ID)).thenReturn(profileDTO);

        mockMvc.perform(get("/api/profiles/{id}", TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    @Test
    @DisplayName("GET /api/profiles - Success (200)")
    @WithMockUser
    void getAllProfiles_Success() throws Exception {
        List<ProfileDTO> profiles = Collections.singletonList(profileDTO);
        when(profileService.getAllProfiles()).thenReturn(profiles);

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(TEST_ID));
    }

    @Test
    @DisplayName("DELETE /api/profiles/{id} - Success (204)")
    @WithMockUser
    void deleteProfile_Success() throws Exception {
        doNothing().when(profileService).deleteProfile(TEST_ID);

        mockMvc.perform(delete("/api/profiles/{id}", TEST_ID)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(profileService, times(1)).deleteProfile(TEST_ID);
    }
}