package com.acc.serviceimpl;

import com.acc.config.JwtUtil;
import com.acc.dto.AdminDTO;
import com.acc.dto.AuthResponseDTO;
import com.acc.dto.UserDTO;
import com.acc.entity.Admin;
import com.acc.entity.Role;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.AdminRepository;
import com.acc.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Admin Service Unit Tests")
class AdminServiceImplTest {

    @Mock
    private AdminRepository adminRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AdminServiceImpl adminService;

    private Admin admin;
    private AdminDTO adminDTO;

    @BeforeEach
    void setUp() {
        admin = new Admin();
        admin.setId(1L);
        admin.setUsername("superadmin");
        admin.setEmail("admin@acc.com");

        adminDTO = new AdminDTO();
        adminDTO.setUserName("superadmin");
        adminDTO.setEmail("admin@acc.com");
        adminDTO.setPassword("password123");
    }

    @Nested
    @DisplayName("Admin Registration")
    class RegistrationTests {

        @Test
        @DisplayName("Should successfully register admin when data is valid")
        void registerAdmin_Success() {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");

            when(adminRepository.findByUsername(anyString())).thenReturn(Optional.empty());
            when(adminRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminRole));
            when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
            when(adminRepository.save(any(Admin.class))).thenReturn(admin);

            AdminDTO result = adminService.registerAdmin(adminDTO);

            assertThat(result).isNotNull();
            assertThat(result.getUserName()).isEqualTo("superadmin");
            verify(adminRepository).save(any(Admin.class));
        }

        @Test
        @DisplayName("Should throw exception when username already exists")
        void registerAdmin_DuplicateUsername() {
            when(adminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));

            assertThatThrownBy(() -> adminService.registerAdmin(adminDTO))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Username already exists");
        }
    }

    @Nested
    @DisplayName("Admin Login")
    class LoginTests {

        @Test
        @DisplayName("Should return valid AuthResponse on successful login")
        void loginAdmin_Success() {
            UserDTO loginRequest = new UserDTO();
            loginRequest.setUsername("superadmin");
            loginRequest.setPassword("password123");

            Authentication auth = mock(Authentication.class);
            UserDetails userDetails = mock(UserDetails.class);

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
            when(auth.getPrincipal()).thenReturn(userDetails);
            when(jwtUtil.generateToken(userDetails)).thenReturn("mocked-jwt-token");

            AuthResponseDTO response = adminService.loginAdmin(loginRequest);

            assertThat(response.getToken()).isEqualTo("mocked-jwt-token");
            assertThat(response.getRole()).isEqualTo("ADMIN");
        }
    }

    @Nested
    @DisplayName("Admin Deletion")
    class DeleteTests {

        @Test
        @DisplayName("Should delete admin if ID exists")
        void deleteAdmin_Success() {
            when(adminRepository.findById(1L)).thenReturn(Optional.of(admin));

            adminService.deleteAdmin(1L);

            verify(adminRepository, times(1)).delete(admin);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for invalid ID")
        void deleteAdmin_NotFound() {
            when(adminRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> adminService.deleteAdmin(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}