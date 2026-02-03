package com.acc.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.acc.dto.AuthRequestDTO;
import com.acc.dto.AuthResponseDTO;
import com.acc.dto.UserDTO;
import com.acc.entity.User;
import com.acc.service.AuthService;
import com.acc.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private static final String EMAIL_KEY = "email";
    private static final String ERROR_KEY = "error";

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final AuthService authService;


    public AuthController(AuthenticationManager authenticationManager,
                          UserService userService,
                          AuthService authService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@Validated @RequestBody UserDTO userDto) {
        log.info("Attempting to register new user with username: {}", userDto.getUsername());
        Map<String, Object> response = new HashMap<>();

        try {
            User registeredUser = userService.save(userDto);
            log.info("User registered successfully. User ID: {}", registeredUser.getId());

            response.put("message", "User registered successfully.");
            response.put("userId", registeredUser.getId());
            response.put("username", registeredUser.getUsername());
            response.put(EMAIL_KEY, registeredUser.getEmail());

            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (DataIntegrityViolationException e) {
            log.warn("Registration failed: Username or email already exists.");
            response.put(ERROR_KEY, "Registration failed: Username or email already exists.");
            return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        } catch (Exception e) {
            log.error("Error during registration", e);
            response.put(ERROR_KEY, e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@Validated @RequestBody AuthRequestDTO authRequestDTO) {
        String email = authRequestDTO.getEmail();
        log.info("Login Step 1: Validating credentials for: {}", email);

        try {
            // This will trigger UserServiceImpl.loadUserByUsername and BCrypt password check
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, authRequestDTO.getPassword())
            );

            log.info("Login Step 2: Credentials valid. Sending OTP to {}", email);
            authService.generateAndSendOtp(email);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "OTP_REQUIRED");
            response.put(EMAIL_KEY, email); // Used EMAIL_KEY constant here
            response.put("message", "Credentials verified. Check your email for OTP.");

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            log.warn("Login failed: Invalid password for {}", email);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap(ERROR_KEY, "Invalid email or password."));
        } catch (AuthenticationException e) {
            log.error("Authentication failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap(ERROR_KEY, "Authentication failed."));
        }
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<AuthResponseDTO> verifyOtp(@RequestBody Map<String, String> request) {
        String email = request.get(EMAIL_KEY);
        String otp = request.get("otp");

        try {
            AuthResponseDTO response = authService.verifyOtp(email, otp);
            log.info("OTP verified for user: {}", email);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.warn("OTP verification failed for {}: {}", email, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponseDTO(null, e.getMessage()));
        }
    }

    @GetMapping("/admin/welcome")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> welcomeAdmin() {
        return ResponseEntity.ok("Welcome, Admin!");
    }

    @GetMapping("/user/welcome")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<String> welcomeUser() {
        return ResponseEntity.ok("Welcome, User!");
    }
}