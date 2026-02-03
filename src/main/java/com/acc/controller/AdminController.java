package com.acc.controller;

import com.acc.dto.AdminDTO;
import com.acc.dto.AuthResponseDTO;
import com.acc.dto.UserDTO;
import com.acc.exception.ResourceNotFoundException;
import com.acc.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Nonnull;
import java.util.Objects;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;

    /**
     * Constructor Injection with Null Safety.
     * Using Objects.requireNonNull ensures the 'adminService' is not null at runtime,
     * satisfying SonarQube's requirement to guarantee the non-null contract.
     */
    public AdminController(@Nonnull AdminService adminService) {
        this.adminService = Objects.requireNonNull(adminService, "AdminService must not be null");
    }

    @PostMapping("/register")
    public ResponseEntity<AdminDTO> registerAdmin(@Validated @RequestBody AdminDTO adminDto) {
        try {
            log.info("Attempting to register admin with email: {}", adminDto.getEmail());
            AdminDTO registeredAdmin = adminService.registerAdmin(adminDto);
            return new ResponseEntity<>(registeredAdmin, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Log once, handle locally (no rethrow), satisfying S2139
            log.error("Admin registration failed due to invalid argument: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        } catch (ResourceNotFoundException e) {
            log.error("Admin registration failed - role not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            // Specific contextual logging for unexpected errors
            log.error("An unexpected error occurred during admin registration for email: {}", adminDto.getEmail(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginAdmin(@Validated @RequestBody UserDTO userDto) {
        try {
            log.info("Admin login attempt for email: {}", userDto.getEmail());
            AuthResponseDTO authResponse = adminService.loginAdmin(userDto);
            return new ResponseEntity<>(authResponse, HttpStatus.OK);
        } catch (AuthenticationException e) {
            log.warn("Admin login failed for user {}: {}", userDto.getEmail(), e.getMessage());
            return new ResponseEntity<>(new AuthResponseDTO(null, "Invalid username or password."), HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            log.error("An unexpected error occurred during admin login for user {}", userDto.getEmail(), e);
            return new ResponseEntity<>(new AuthResponseDTO(null, "An internal error occurred during login."), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}