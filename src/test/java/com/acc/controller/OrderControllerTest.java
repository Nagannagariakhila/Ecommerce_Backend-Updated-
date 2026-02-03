package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.OrderDTO;
import com.acc.service.OrderService;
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

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtUtil jwtUtil; // Required to satisfy JwtFilter dependency

    @Autowired
    private ObjectMapper objectMapper;

    private OrderDTO orderDTO;
    private static final Long TEST_ORDER_ID = 101L;
    private static final Long TEST_CART_ID = 50L;
    private static final Long TEST_CUSTOMER_ID = 1L;

    @BeforeEach
    void setUp() {
        orderDTO = new OrderDTO();
        orderDTO.setId(TEST_ORDER_ID);
        // orderDTO.setTotalAmount(250.0); // Set other fields as per your DTO
    }

    @Test
    @DisplayName("POST /from-cart/{cartId} - Success (201)")
    @WithMockUser
    void createOrderFromCart_Success() throws Exception {
        when(orderService.createOrderFromCart(TEST_CART_ID)).thenReturn(orderDTO);

        mockMvc.perform(post("/api/orders/from-cart/{cartId}", TEST_CART_ID)
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(TEST_ORDER_ID));

        verify(orderService, times(1)).createOrderFromCart(TEST_CART_ID);
    }

    @Test
    @DisplayName("POST /customer/{customerId}/partial - Success")
    @WithMockUser
    void createPartialOrder_Success() throws Exception {
        when(orderService.savePartialOrder(eq(TEST_CUSTOMER_ID), any(OrderDTO.class))).thenReturn(orderDTO);

        mockMvc.perform(post("/api/orders/customer/{customerId}/partial", TEST_CUSTOMER_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ORDER_ID));
    }

    @Test
    @DisplayName("GET /api/orders - Success")
    @WithMockUser
    void getAllOrders_Success() throws Exception {
        List<OrderDTO> orders = Collections.singletonList(orderDTO);
        when(orderService.getAllOrders()).thenReturn(orders);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(TEST_ORDER_ID));
    }

    @Test
    @DisplayName("GET /customer/{customerId} - Success")
    @WithMockUser
    void getOrdersByCustomerId_Success() throws Exception {
        when(orderService.getOrdersByCustomerId(TEST_CUSTOMER_ID)).thenReturn(Collections.singletonList(orderDTO));

        mockMvc.perform(get("/api/orders/customer/{customerId}", TEST_CUSTOMER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("PUT /{id} - Success")
    @WithMockUser
    void updateOrder_Success() throws Exception {
        when(orderService.updateOrder(eq(TEST_ORDER_ID), any(OrderDTO.class))).thenReturn(orderDTO);

        mockMvc.perform(put("/api/orders/{id}", TEST_ORDER_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ORDER_ID));
    }

    @Test
    @DisplayName("DELETE /{id} - Success (204)")
    @WithMockUser
    void deleteOrder_Success() throws Exception {
        doNothing().when(orderService).deleteOrder(TEST_ORDER_ID);

        mockMvc.perform(delete("/api/orders/{id}", TEST_ORDER_ID)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).deleteOrder(TEST_ORDER_ID);
    }
}