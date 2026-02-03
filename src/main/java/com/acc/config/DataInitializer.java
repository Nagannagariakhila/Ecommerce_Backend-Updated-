package com.acc.config;

import com.acc.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Component to ensure all existing user passwords are encrypted using BCrypt
 * during application startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {


    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Starting password verification check...");

        userRepository.findAll().forEach(user -> {
            String currentPassword = user.getPassword();


            if (currentPassword != null && !currentPassword.startsWith("$2a$")) {
                log.info("Updating plain-text password for user: {}", user.getEmail());


                String encodedPassword = passwordEncoder.encode(currentPassword);
                user.setPassword(encodedPassword);

                userRepository.save(user);
            }
        });

        log.info("System Check: All user passwords verified as BCrypt.");
    }
}