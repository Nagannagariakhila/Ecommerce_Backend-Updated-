package com.acc;

import com.acc.elasticsearch.serviceimpl.ProductDocumentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class ECommerceApplication1ApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @MockBean
    private ProductDocumentService productDocumentService;

    // We mock the DataLoader to prevent it from running its logic during context startup
    @MockBean(name = "dataLoader")
    private Object dataLoader;

    @Test
    @DisplayName("Context Load Test: Verifies all beans initialize with test properties")
    void contextLoads() {
        assertNotNull(applicationContext, "The Application Context should load successfully");
    }
}