package com.acc.controller;
import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.CustomerDTO;
import com.acc.dto.UserDTO;
import com.acc.dto.ProfileDTO;
import com.acc.service.CustomerService;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private CustomerDTO customerDTO;
    private static final String TEST_CODE = "CUST-101";
    private static final String TEST_EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {

        UserDTO user = new UserDTO();
        user.setEmail(TEST_EMAIL);

        ProfileDTO profile = new ProfileDTO();


        customerDTO = new CustomerDTO();
        customerDTO.setCustomerCode(TEST_CODE);
        customerDTO.setUserDetails(user);
        customerDTO.setProfileDetails(profile);
    }

    @Test
    @DisplayName("POST /register - Success")
    @WithMockUser
    void registerCustomer_Success() throws Exception {
        when(customerService.saveCustomer(any(CustomerDTO.class))).thenReturn(customerDTO);

        mockMvc.perform(post("/api/customers/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerCode").value(TEST_CODE));
    }

    @Test
    @DisplayName("GET /{customerId} - Success")
    @WithMockUser
    void getCustomerById_Success() throws Exception {

        when(customerService.getCustomerById(1L)).thenReturn(customerDTO);

        mockMvc.perform(get("/api/customers/{customerId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerCode").value(TEST_CODE));
    }

    @Test
    @DisplayName("DELETE /{customerId} - Success")
    @WithMockUser
    void deleteCustomer_Success() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/customers/{customerId}", 1L)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(customerService, times(1)).deleteCustomer(1L);
    }

    @Test
    @DisplayName("PUT /{customerId} - Success")
    @WithMockUser
    void updateCustomer_Success() throws Exception {
        when(customerService.updateCustomer(eq(1L), any(CustomerDTO.class))).thenReturn(customerDTO);

        mockMvc.perform(put("/api/customers/{customerId}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerCode").value(TEST_CODE));
    }
}