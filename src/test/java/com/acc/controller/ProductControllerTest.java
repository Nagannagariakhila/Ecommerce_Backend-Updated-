package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.BulkUploadResponse;
import com.acc.dto.ProductDTO;
import com.acc.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.io.IOException;
import java.math.BigDecimal;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductDTO productDTO;
    private static final Long TEST_ID = 1L;

    @BeforeEach
    void setUp() {
        productDTO = new ProductDTO();
        productDTO.setId(TEST_ID);
        productDTO.setName("Smartphone");
        productDTO.setPrice(BigDecimal.valueOf(49999.00));
    }

    @Test
    @DisplayName("POST /api/products - Success")
    @WithMockUser
    void addProduct_Success() throws Exception {
        when(productService.addProduct(any(ProductDTO.class))).thenReturn(productDTO);

        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Smartphone"));
    }

    @Test
    @DisplayName("PUT /api/products/{productId} - Success")
    @WithMockUser
    void updateProduct_Success() throws Exception {
        when(productService.updateProduct(any(ProductDTO.class), eq(TEST_ID))).thenReturn(productDTO);

        mockMvc.perform(put("/api/products/{productId}", TEST_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    @Test
    @DisplayName("DELETE /api/products/{productId} - Success")
    @WithMockUser
    void deleteProduct_Success() throws Exception {
        doNothing().when(productService).deleteProduct(TEST_ID);

        mockMvc.perform(delete("/api/products/{productId}", TEST_ID)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product and related cart items deleted successfully."));
    }

    @Test
    @DisplayName("POST /api/products/upload - Success CSV")
    @WithMockUser
    void uploadFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "products.csv",
                "text/csv", "id,name,price\n1,Test,100".getBytes());

        BulkUploadResponse response = new BulkUploadResponse("Success", 10, 8, 2, null);
        when(productService.saveProductsFromCsv(any())).thenReturn(response);

        mockMvc.perform(multipart("/api/products/upload").file(file).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordsAdded").value(8))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("POST /api/products/upload - Invalid File Format (400)")
    @WithMockUser
    void uploadFile_InvalidFormat() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "image.png",
                "image/png", "fake data".getBytes());

        mockMvc.perform(multipart("/api/products/upload").file(file).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/products/upload-kafka - Success (202 Accepted)")
    @WithMockUser
    void uploadProductsToKafka_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "data.csv",
                "text/csv", "data".getBytes());

        BulkUploadResponse response = new BulkUploadResponse("Processing", 5, 5, 0, null);
        when(productService.saveProductsFromCsv(any())).thenReturn(response);

        mockMvc.perform(multipart("/api/products/upload-kafka").file(file).with(csrf()))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.recordsAdded").value(5));
    }

    @Test
    @DisplayName("POST /api/products/upload-kafka - Empty File (400)")
    @WithMockUser
    void uploadKafka_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "", "text/csv", new byte[0]);

        mockMvc.perform(multipart("/api/products/upload-kafka").file(file).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please select a file to upload."));
    }

    @Test
    @DisplayName("POST /api/products/upload - Service Exception (500)")
    @WithMockUser
    void uploadFile_InternalError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", "data".getBytes());

        when(productService.saveProductsFromCsv(any())).thenThrow(new IOException("Disk Full"));

        mockMvc.perform(multipart("/api/products/upload").file(file).with(csrf()))
                .andExpect(status().isInternalServerError());
    }
}