package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.entity.Invoice;
import com.acc.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InvoiceController.class)
@Import(GlobalExceptionHandler.class)
class InvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InvoiceService invoiceService;

    @MockBean
    private JwtUtil jwtUtil; // Essential for satisfying JwtFilter dependency

    private Invoice mockInvoice;
    private static final String ORDER_CODE = "ORD-123";
    private static final String CUSTOMER_CODE = "CUST-456";
    private static final String INVOICE_NUM = "INV-001";

    @BeforeEach
    void setUp() {
        mockInvoice = new Invoice();
        mockInvoice.setInvoiceNumber(INVOICE_NUM);
        // Set other necessary fields based on your Invoice entity
    }

    @Test
    @DisplayName("GET /generate/{orderCode} - Success")
    @WithMockUser
    void generateInvoiceForOrder_Success() throws Exception {
        when(invoiceService.generateInvoice(ORDER_CODE)).thenReturn(mockInvoice);

        mockMvc.perform(get("/api/invoices/generate/{orderCode}", ORDER_CODE))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.invoiceNumber").value(INVOICE_NUM));

        verify(invoiceService, times(1)).generateInvoice(ORDER_CODE);
    }

    @Test
    @DisplayName("GET /generate/pdf/{orderCode} - Returns PDF Byte Array")
    @WithMockUser
    void generatePdfInvoiceForOrder_Success() throws Exception {
        byte[] mockPdfContent = "fake-pdf-content".getBytes();

        when(invoiceService.generateInvoice(ORDER_CODE)).thenReturn(mockInvoice);
        when(invoiceService.generatePdfInvoice(any(Invoice.class))).thenReturn(mockPdfContent);

        mockMvc.perform(get("/api/invoices/generate/pdf/{orderCode}", ORDER_CODE))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "form-data; name=\"inline\"; filename=\"invoice_" + INVOICE_NUM + ".pdf\""))
                .andExpect(content().bytes(mockPdfContent));
    }

    @Test
    @DisplayName("GET /generate/pdf/customer/{customerCode} - Success")
    @WithMockUser
    void generatePdfInvoiceForCustomer_Success() throws Exception {
        byte[] mockPdfContent = "fake-pdf-customer-content".getBytes();

        when(invoiceService.generateInvoiceByCustomerCode(CUSTOMER_CODE)).thenReturn(mockInvoice);
        when(invoiceService.generatePdfInvoice(any(Invoice.class))).thenReturn(mockPdfContent);

        mockMvc.perform(get("/api/invoices/generate/pdf/customer/{customerCode}", CUSTOMER_CODE))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE))
                .andExpect(content().bytes(mockPdfContent));

        verify(invoiceService, times(1)).generateInvoiceByCustomerCode(CUSTOMER_CODE);
    }

    @Test
    @DisplayName("GET /generate/pdf/{orderCode} - Handles Service Exception")
    @WithMockUser
    void generatePdfInvoice_Failure() throws Exception {
        // Simulate a scenario where invoice generation fails
        when(invoiceService.generateInvoice(ORDER_CODE)).thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(get("/api/invoices/generate/pdf/{orderCode}", ORDER_CODE))
                .andExpect(status().isInternalServerError());
        // Note: status depends on your GlobalExceptionHandler mapping for RuntimeException
    }
}