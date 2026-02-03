package com.acc.config;

import com.acc.elasticsearch.serviceimpl.ProductDocumentService;
import jakarta.persistence.EntityManagerFactory;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // Add this
import org.springframework.security.core.userdetails.UserDetailsService;

@TestConfiguration
@EnableMethodSecurity
public class TestGlobalConfig {

    @Bean
    @Primary
    public ProductDocumentService productDocumentService() {
        return Mockito.mock(ProductDocumentService.class);
    }

    @Bean
    @Primary
    public JwtUtil jwtUtil() {
        return Mockito.mock(JwtUtil.class);
    }

    /**
     * This satisfies the 'entityManagerFactory' requirement
     * without starting a real database.
     */
    @Bean
    @Primary
    public EntityManagerFactory entityManagerFactory() {
        return Mockito.mock(EntityManagerFactory.class);
    }

    @Bean
    @Primary
    public UserDetailsService userDetailsService() {
        return Mockito.mock(UserDetailsService.class);
    }
}