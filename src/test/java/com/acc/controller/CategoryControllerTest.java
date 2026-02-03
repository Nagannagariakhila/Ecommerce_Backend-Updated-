package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.entity.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@Import(GlobalExceptionHandler.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Required to prevent the "Parameter 0 of constructor in JwtFilter" error
    @MockBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("GET /api/categories - Success should return all enum values")
    @WithMockUser
    void getAllCategories_Success() throws Exception {
        // Calculate the expected number of categories from the actual Enum
        int expectedSize = Category.values().length;
        String firstCategory = Category.values()[0].name();

        mockMvc.perform(get("/api/categories")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(expectedSize))
                // Verify the first element matches the enum name to ensure correct serialization
                .andExpect(jsonPath("$[0]").value(firstCategory));
    }

    @Test
    @DisplayName("GET /api/categories - Unauthorized should return 401 when no user")
    void getAllCategories_Unauthorized() throws Exception {
        // We omit @WithMockUser to test security constraints
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isUnauthorized());
    }
}