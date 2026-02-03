package com.acc.serviceimpl;

import com.acc.config.JwtUtil;
import com.acc.dto.*;
import com.acc.entity.*;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.*;
import com.acc.util.CustomerCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock private CustomerRepository customerRepository;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CustomerCodeGenerator customerCodeGenerator;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtUtil jwtUtil;
    @Mock private ProfileRepository profileRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(customerService, "self", customerService);
    }

    @Test
    @DisplayName("Should successfully save a new customer with CH00 format")
    void shouldSaveCustomerSuccessfully() {
        // Arrange
        final CustomerDTO inputDto = createSampleCustomerDTO();
        final Role role = new Role();
        role.setName("ROLE_CUSTOMER");
        final Long mockId = 1L;
        final String expectedCode = "CH001";

        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encodedPass");
        when(roleRepository.findByName("ROLE_CUSTOMER")).thenReturn(Optional.of(role));

        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            if (c.getId() == null) {
                c.setId(mockId);
            }
            return c;
        });

        // Update the mock to return the CH format
        when(customerCodeGenerator.generateCode(mockId)).thenReturn(expectedCode);

        // Act
        final CustomerDTO result = customerService.saveCustomer(inputDto);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCode, result.getCustomerCode(), "The customer code should follow the CH00x format");
        verify(customerRepository, atLeastOnce()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when customer ID does not exist")
    void shouldThrowExceptionWhenIdNotFound() {
        final Long nonExistentId = 99L;
        when(customerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerById(nonExistentId));
    }

    private CustomerDTO createSampleCustomerDTO() {
        final UserDTO user = new UserDTO();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password123");

        final CustomerDTO dto = new CustomerDTO();
        dto.setUserDetails(user);
        return dto;
    }
}