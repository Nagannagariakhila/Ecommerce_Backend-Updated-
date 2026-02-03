package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.PaymentDTO;
import com.acc.service.PaymentQrCodeService;
import com.acc.service.PaymentService;
import com.acc.service.RazorpayService;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@Import(GlobalExceptionHandler.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RazorpayService razorpayService;

    @MockBean
    private PaymentService paymentService;

    @MockBean
    private PaymentQrCodeService paymentQrCodeService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private PaymentDTO paymentDTO;
    private static final Long TEST_ID = 1L;
    private static final String ORDER_CODE = "ORD-123";

    @BeforeEach
    void setUp() {
        paymentDTO = new PaymentDTO();
        paymentDTO.setId(TEST_ID);
        paymentDTO.setAmount(BigDecimal.valueOf(500.00));
        paymentDTO.setStatus("SUCCESS");
    }

    @Test
    @DisplayName("GET /generate-qr-code - Returns Image PNG")
    @WithMockUser
    void generateQrCode_Success() throws Exception {
        byte[] mockQr = {1, 2, 3, 4};
        when(paymentQrCodeService.generateUpiQrCode(anyString(), anyString(), anyDouble(), anyString(), anyInt(), anyInt()))
                .thenReturn(mockQr);

        mockMvc.perform(get("/api/payments/generate-qr-code")
                        .param("orderCode", ORDER_CODE)
                        .param("amount", "500.0")
                        .param("receiverName", "Test Store"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG_VALUE))
                .andExpect(content().bytes(mockQr));
    }

    @Test
    @DisplayName("POST /create-order - Success")
    @WithMockUser
    void createRazorpayOrder_Success() throws Exception {
        String mockRazorpayOrder = "order_9A33Xdb9W8o12";
        when(razorpayService.createOrder(anyDouble())).thenReturn(mockRazorpayOrder);

        mockMvc.perform(post("/api/payments/create-order")
                        .param("amount", "500.00")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(mockRazorpayOrder));
    }

    @Test
    @DisplayName("POST /api/payments - Success (201)")
    @WithMockUser
    void createPayment_Success() throws Exception {
        when(paymentService.savePayment(any(PaymentDTO.class))).thenReturn(paymentDTO);

        mockMvc.perform(post("/api/payments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    @DisplayName("GET /{id} - Success")
    @WithMockUser
    void getPaymentById_Success() throws Exception {
        when(paymentService.getPaymentById(TEST_ID)).thenReturn(paymentDTO);

        mockMvc.perform(get("/api/payments/{id}", TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    @Test
    @DisplayName("PATCH /{id}/status - Success")
    @WithMockUser
    void updatePaymentStatus_Success() throws Exception {
        paymentDTO.setStatus("COMPLETED");
        Map<String, String> requestBody = Collections.singletonMap("status", "COMPLETED");
        when(paymentService.updatePaymentStatus(TEST_ID, "COMPLETED")).thenReturn(paymentDTO);

        mockMvc.perform(patch("/api/payments/{id}/status", TEST_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("DELETE /{id} - Success (204)")
    @WithMockUser
    void deletePayment_Success() throws Exception {
        doNothing().when(paymentService).deletePayment(TEST_ID);

        mockMvc.perform(delete("/api/payments/{id}", TEST_ID)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(paymentService, times(1)).deletePayment(TEST_ID);
    }

    @Test
    @DisplayName("POST /create-order - Handles Error")
    @WithMockUser
    void createOrder_Failure() throws Exception {
        when(razorpayService.createOrder(anyDouble())).thenThrow(new RuntimeException("Razorpay API Down"));

        mockMvc.perform(post("/api/payments/create-order")
                        .param("amount", "500.00")
                        .with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Razorpay API Down"));
    }
}