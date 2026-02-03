package com.acc.controller;

import com.acc.dto.AuthResponseDTO;
import com.acc.dto.UpdateUserRolesRequest;
import com.acc.dto.UserDTO;
import com.acc.entity.Role;
import com.acc.entity.SuperAdmin;
import com.acc.repository.RoleRepository;
import com.acc.repository.UserRepository;
import com.acc.service.AuthService;
import com.acc.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/superadmin")
public class SuperAdminController {

    private static final Logger logger = LoggerFactory.getLogger(SuperAdminController.class);
    private static final String ERR_KEY = "error";

    private final UserRepository userRepository;
    private final AuthService authService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    public SuperAdminController(UserRepository userRepository,
                                AuthService authService,
                                RoleRepository roleRepository,
                                PasswordEncoder passwordEncoder,
                                UserService userService) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody SuperAdmin superAdmin) {
        if (userRepository.findByEmail(superAdmin.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
        }

        Role superAdminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseThrow(() -> new IllegalStateException("ROLE_SUPER_ADMIN not found in database."));

        superAdmin.setRoles(Collections.singleton(superAdminRole));

        if (passwordEncoder != null && superAdmin.getPassword() != null && !superAdmin.getPassword().isBlank()) {
            superAdmin.setPassword(passwordEncoder.encode(superAdmin.getPassword()));
        } else {
            superAdmin.setPassword("");
        }

        userRepository.save(superAdmin);
        authService.generateAndSendOtp(superAdmin.getEmail());

        return ResponseEntity.ok("Super Admin registered. OTP sent to email.");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestParam String email, @RequestParam String otp) {
        AuthResponseDTO authResponse = authService.verifyOtp(email, otp);
        return ResponseEntity.ok(authResponse);
    }

    /**
     * Updated: Allows both SUPER_ADMIN and ADMIN to view the dashboard.
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<String> superAdminDashboard() {
        return ResponseEntity.ok("Welcome! You have access to the Management Dashboard.");
    }

    /**
     * Updated: Allows both SUPER_ADMIN and ADMIN to update user roles.
     */
    @PutMapping("/users/roles")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<Object> updateUserRoles(@RequestBody UpdateUserRolesRequest request) {
        logger.debug("Received request to update roles for identifier: {} with roles: {}",
                request.getIdentifier(), request.getRoles());
        try {
            UserDTO updatedUser = userService.updateUserRoles(request.getIdentifier(), request.getRoles());
            return ResponseEntity.ok(updatedUser);
        } catch (UsernameNotFoundException e) {
            logger.error("User not found for role update: {}", request.getIdentifier());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap(ERR_KEY, e.getMessage()));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid role assignment attempt: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Collections.singletonMap(ERR_KEY, e.getMessage()));
        } catch (Exception e) {
            logger.error("An unexpected error occurred during role update: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap(ERR_KEY, "An internal server error occurred."));
        }
    }

    /**
     * Updated: Allows both SUPER_ADMIN and ADMIN to fetch the full user list.
     */
    @GetMapping("/users")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
}