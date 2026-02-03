package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil; // Add this import
import com.acc.dto.AddItemToCartRequestDTO;
import com.acc.dto.CartDTO;
import com.acc.service.CartService;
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

@WebMvcTest(CartController.class)
@Import(GlobalExceptionHandler.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    // FIX: Mocking JwtUtil satisfies the dependency in JwtFilter
    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private CartDTO cartDTO;
    private static final Long CUSTOMER_ID = 1L;
    private static final Long PRODUCT_ID = 100L;
    private static final Long CART_ID = 50L;

    @BeforeEach
    void setUp() {
        cartDTO = new CartDTO();
        cartDTO.setId(CART_ID);
        cartDTO.setCustomerId(CUSTOMER_ID);
    }

    @Test
    @DisplayName("GET /api/carts/customer/{id} - Success")
    @WithMockUser
    void getOrCreateCart_Success() throws Exception {
        when(cartService.getOrCreateCart(CUSTOMER_ID)).thenReturn(cartDTO);

        mockMvc.perform(get("/api/carts/customer/{customerId}", CUSTOMER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CART_ID))
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID));

        verify(cartService, times(1)).getOrCreateCart(CUSTOMER_ID);
    }

    @Test
    @DisplayName("POST /api/carts/{id}/items - Success")
    @WithMockUser
    void addProductToCart_Success() throws Exception {
        AddItemToCartRequestDTO request = new AddItemToCartRequestDTO();
        request.setProductId(PRODUCT_ID);
        request.setQuantity(2);

        when(cartService.addProductToCart(eq(CUSTOMER_ID), any(AddItemToCartRequestDTO.class)))
                .thenReturn(cartDTO);

        mockMvc.perform(post("/api/carts/{customerId}/items", CUSTOMER_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CART_ID));
    }

    @Test
    @DisplayName("DELETE /api/carts/{id}/clear - Success")
    @WithMockUser
    void clearCart_Success() throws Exception {
        doNothing().when(cartService).clearCart(CUSTOMER_ID);

        mockMvc.perform(delete("/api/carts/{customerId}/clear", CUSTOMER_ID)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(cartService, times(1)).clearCart(CUSTOMER_ID);
    }

    @Test
    @DisplayName("GET /api/carts - Success")
    @WithMockUser
    void getAllCarts_Success() throws Exception {
        List<CartDTO> carts = Collections.singletonList(cartDTO);
        when(cartService.getAllCarts()).thenReturn(carts);

        mockMvc.perform(get("/api/carts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(CART_ID));
    }
}