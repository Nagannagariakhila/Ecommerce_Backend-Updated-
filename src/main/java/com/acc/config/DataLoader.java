package com.acc.config;

import com.acc.entity.*;
import com.acc.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final SuperAdminRepository superAdminRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.password}")
    private String superAdminPassword;

    public DataLoader(RoleRepository roleRepository, UserRepository userRepository,
                      SuperAdminRepository superAdminRepository, ProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.superAdminRepository = superAdminRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1. Setup Roles
        createRoleIfNotFound("ROLE_SUPER_ADMIN");
        createRoleIfNotFound("ROLE_ADMIN");
        createRoleIfNotFound("ROLE_USER");
        createRoleIfNotFound("ROLE_CUSTOMER");

        // 2. Setup Super Admin
        if (userRepository.findByUsernameWithRoles("superadmin").isEmpty()) {
            // FIX: Use orElseThrow instead of .get() to safely handle the Optional
            Role adminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                    .orElseThrow(() -> new IllegalStateException("ROLE_SUPER_ADMIN could not be found or created"));

            SuperAdmin sa = new SuperAdmin();
            sa.setUsername("superadmin");
            sa.setEmail("superadmin@example.com");
            sa.setPassword(passwordEncoder.encode(superAdminPassword));
            sa.setRoles(Set.of(adminRole));
            superAdminRepository.save(sa);
            log.info("Super Admin created.");
        }

        // 3. Setup Sample Products (Fixes empty product-list)
        if (productRepository.count() == 0) {
            Product p1 = new Product(null, "Fresh Apples", "Organic red apples", "apple_url",
                    new BigDecimal("2.99"), 50, Category.FRUITS);
            Product p2 = new Product(null, "Whole Milk", "1 Gallon Milk", "milk_url",
                    new BigDecimal("3.50"), 20, Category.DAIRY);
            productRepository.save(p1);
            productRepository.save(p2);
            log.info("Sample products seeded.");
        }
    }

    private void createRoleIfNotFound(String roleName) {
        if (roleRepository.findByName(roleName).isEmpty()) {
            roleRepository.save(new Role(roleName));
        }
    }
}