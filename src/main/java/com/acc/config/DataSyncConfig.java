package com.acc.config;

import com.acc.elasticsearch.serviceimpl.ProductDocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSyncConfig {
    private static final Logger logger = LoggerFactory.getLogger(DataSyncConfig.class);

    @Bean
    public CommandLineRunner synchronizeData(ProductDocumentService productDocumentService) {
        return args -> {
            logger.info("Starting synchronization of product data to Elasticsearch...");
            try {
                productDocumentService.saveAllProductsToElasticsearch();
                logger.info("Synchronization complete.");
            } catch (Exception e) {
                logger.error("Error during data synchronization: {}", e.getMessage());
            }
        };
    }
}