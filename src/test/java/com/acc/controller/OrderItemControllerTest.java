package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.OrderItemDTO;
import com.acc.dto.ProductDTO;
import com.acc.entity.Category;
import com.acc.service.OrderItemService;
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

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderItemController.class)
@Import(GlobalExceptionHandler.class)
class OrderItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderItemService orderItemService;

    @MockBean
    private JwtUtil jwtUtil; // Prevents ApplicationContext failure

    @Autowired
    private ObjectMapper objectMapper;

    private OrderItemDTO orderItemDTO;
    private static final Long TEST_ID = 1L;
    private static final BigDecimal PRICE = BigDecimal.valueOf(100.00);
    private static final BigDecimal DISCOUNTED_PRICE = BigDecimal.valueOf(90.00);

    @BeforeEach
    void setUp() {
        // Correctly mapping to your ProductDTO fields
        ProductDTO product = new ProductDTO();
        product.setId(50L);
        product.setName("Test Product"); // Fixed: matches getName/setName in ProductDTO
        product.setPrice(PRICE);
        // Using an Enum value from Category
        product.setCategory(Category.values()[0]);

        orderItemDTO = new OrderItemDTO();
        orderItemDTO.setId(TEST_ID);
        orderItemDTO.setProductDetails(product);
        orderItemDTO.setQuantity(1);
        orderItemDTO.setPrice(PRICE);
        orderItemDTO.setDiscountPercentage(10.0);
        orderItemDTO.setDiscountedPrice(DISCOUNTED_PRICE);
        orderItemDTO.setOrderId(101L);
    }

    @Test
    @DisplayName("POST /api/order-items - Success (201)")
    @WithMockUser
    void createOrderItem_Success() throws Exception {
        when(orderItemService.saveOrderItem(any(OrderItemDTO.class))).thenReturn(orderItemDTO);

        mockMvc.perform(post("/api/order-items")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderItemDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(TEST_ID))
                .andExpect(jsonPath("$.price").value(PRICE.doubleValue()));
    }

    @Test
    @DisplayName("GET /api/order-items/{id} - Success (200)")
    @WithMockUser
    void getOrderItemById_Success() throws Exception {
        when(orderItemService.getOrderItemById(TEST_ID)).thenReturn(orderItemDTO);

        mockMvc.perform(get("/api/order-items/{id}", TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID))
                .andExpect(jsonPath("$.productDetails.name").value("Test Product"));
    }

    @Test
    @DisplayName("PUT /api/order-items/{id} - Success (200)")
    @WithMockUser
    void updateOrderItem_Success() throws Exception {
        when(orderItemService.updateOrderItem(eq(TEST_ID), any(OrderItemDTO.class))).thenReturn(orderItemDTO);

        mockMvc.perform(put("/api/order-items/{id}", TEST_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderItemDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    @Test
    @DisplayName("DELETE /api/order-items/{id} - Success (204)")
    @WithMockUser
    void deleteOrderItem_Success() throws Exception {
        doNothing().when(orderItemService).deleteOrderItem(TEST_ID);

        mockMvc.perform(delete("/api/order-items/{id}", TEST_ID)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(orderItemService, times(1)).deleteOrderItem(TEST_ID);
    }

    @Test
    @DisplayName("GET /api/order-items - Success (200)")
    @WithMockUser
    void getAllOrderItems_Success() throws Exception {
        when(orderItemService.getAllOrderItems()).thenReturn(Collections.singletonList(orderItemDTO));

        mockMvc.perform(get("/api/order-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].price").value(PRICE.doubleValue()));
    }
}