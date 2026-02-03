package com.acc.controller;

import com.acc.config.TestGlobalConfig;
import com.acc.dto.AddressDTO;
import com.acc.service.AddressService;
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

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AddressController.class)
@Import(TestGlobalConfig.class) // Satisfies JwtUtil, ProductDocumentService, and EntityManagerFactory
class AddressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddressService addressService;

    @Autowired
    private ObjectMapper objectMapper;

    private AddressDTO addressDTO;

    @BeforeEach
    void setUp() {
        addressDTO = new AddressDTO();
        addressDTO.setId(1L);
        addressDTO.setStreet("123 Main St");
        addressDTO.setCity("Sample City");
        addressDTO.setZipCode("12345");
    }

    @Test
    @DisplayName("POST /api/addresses - Success")
    @WithMockUser
    void createAddress_ShouldReturnCreated() throws Exception {
        when(addressService.createAddress(any(AddressDTO.class))).thenReturn(addressDTO);

        mockMvc.perform(post("/api/addresses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addressDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.street").value("123 Main St"));

        verify(addressService, times(1)).createAddress(any(AddressDTO.class));
    }

    @Test
    @DisplayName("GET /api/addresses/{id} - Success")
    @WithMockUser
    void getAddressById_ShouldReturnAddress() throws Exception {
        when(addressService.getAddressById(1L)).thenReturn(addressDTO);

        mockMvc.perform(get("/api/addresses/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.city").value("Sample City"));
    }

    @Test
    @DisplayName("GET /api/addresses/profile/{profileId} - Success")
    @WithMockUser
    void getAddressesByProfileId_ShouldReturnList() throws Exception {
        List<AddressDTO> list = Arrays.asList(addressDTO);
        when(addressService.getAddressesByProfileId(10L)).thenReturn(list);

        mockMvc.perform(get("/api/addresses/profile/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("PUT /api/addresses/{id} - Success")
    @WithMockUser
    void updateAddress_ShouldReturnUpdatedAddress() throws Exception {
        when(addressService.updateAddress(eq(1L), any(AddressDTO.class))).thenReturn(addressDTO);

        mockMvc.perform(put("/api/addresses/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addressDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.street").value("123 Main St"));
    }

    @Test
    @DisplayName("DELETE /api/addresses/{id} - No Content")
    @WithMockUser
    void deleteAddress_ShouldReturnNoContent() throws Exception {
        doNothing().when(addressService).deleteAddress(1L);

        mockMvc.perform(delete("/api/addresses/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(addressService, times(1)).deleteAddress(1L);
    }

    @Test
    @DisplayName("GET /api/addresses/customer/{customerId} - Success")
    @WithMockUser
    void getAddressesByCustomerId_ShouldReturnList() throws Exception {
        List<AddressDTO> list = Arrays.asList(addressDTO);
        when(addressService.getAddressesByCustomerId(5L)).thenReturn(list);

        mockMvc.perform(get("/api/addresses/customer/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].zipCode").value("12345"));
    }
}