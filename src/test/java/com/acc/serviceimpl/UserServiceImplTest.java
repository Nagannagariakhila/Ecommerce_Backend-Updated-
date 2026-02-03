package com.acc.serviceimpl;

import com.acc.dto.UserDTO;
import com.acc.entity.Admin;
import com.acc.entity.Role;
import com.acc.entity.SuperAdmin;
import com.acc.entity.User;
import com.acc.repository.AdminRepository;
import com.acc.repository.RoleRepository;
import com.acc.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private AdminRepository adminRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDTO userDTO;
    private Role userRole;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        userDTO = new UserDTO();
        userDTO.setUsername("testuser");
        userDTO.setEmail("test@acc.com");
        userDTO.setPassword("password123");
        userDTO.setRoles(Set.of("USER"));

        userRole = new Role();
        userRole.setName("ROLE_USER");

        adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should register a normal User when ROLE_USER is provided")
    void registerUser_Success_NormalUser() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        // Use thenAnswer to return the object passed to save
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final UserDTO result = userService.registerUser(userDTO);

        // Assert
        assertAll("Verify User Registration",
                () -> assertNotNull(result),
                () -> assertEquals("testuser", result.getUsername()),
                () -> verify(userRepository, atLeastOnce()).save(any(User.class))
        );
    }

    @Test
    @DisplayName("Should create an Admin entity when ROLE_ADMIN is provided")
    void registerUser_Success_AdminEntity() {
        // Arrange
        userDTO.setRoles(Set.of("ADMIN"));
        when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final User savedUser = userService.save(userDTO);

        // Assert
        assertTrue(savedUser instanceof Admin, "Saved user should be an instance of Admin");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException if username exists")
    void registerUser_DuplicateUsername() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(userDTO));
    }

    @Test
    @DisplayName("Should load user by email for security authentication")
    void loadUserByUsername_Success_Email() {
        final User user = new User();
        user.setEmail("test@acc.com");
        user.setPassword("hashed");
        user.setRoles(Set.of(userRole));

        when(userRepository.findByEmail("test@acc.com")).thenReturn(Optional.of(user));

        final UserDetails details = userService.loadUserByUsername("test@acc.com");

        assertAll("Verify UserDetails",
                () -> assertEquals("test@acc.com", details.getUsername()),
                () -> assertFalse(details.getAuthorities().isEmpty())
        );
    }

    @Test
    @DisplayName("Should block role modification for Permanent SuperAdmin entity")
    void updateUserRoles_BlockSuperAdmin() {
        final SuperAdmin superAdmin = new SuperAdmin();
        when(userRepository.findByEmail("super@acc.com")).thenReturn(Optional.of(superAdmin));

        final Set<String> newRoles = Set.of("USER");
        assertThrows(IllegalArgumentException.class, () ->
                userService.updateUserRoles("super@acc.com", newRoles)
        );
    }

    @Test
    @DisplayName("Should successfully update roles for a normal User")
    void updateUserRoles_Success() {
        final User normalUser = new User();
        normalUser.setUsername("normalUser");

        when(userRepository.findByEmail("normal@acc.com")).thenReturn(Optional.of(normalUser));
        when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminRole));
        when(userRepository.save(any(User.class))).thenReturn(normalUser);

        final UserDTO result = userService.updateUserRoles("normal@acc.com", Set.of("ADMIN"));

        assertAll("Verify Role Update",
                () -> assertNotNull(result),
                () -> verify(userRepository).save(normalUser)
        );
    }

    @Test
    @DisplayName("Should delete user by ID")
    void deleteUser_Success() {
        final Long userId = 1L;
        userService.deleteUser(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent user by ID")
    void getUserById_NotFound() {
        final Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> userService.getUserById(userId));
    }
}