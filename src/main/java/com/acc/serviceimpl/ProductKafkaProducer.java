package com.acc.serviceimpl;

import com.acc.dto.ProductDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Service to handle Kafka production for Products.
 * marked final to prevent further inheritance depth and comply with SonarQube S110.
 */
@Service
public final class ProductKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(ProductKafkaProducer.class);
    private static final String PRODUCT_UPLOAD_TOPIC = "bulk-upload.products";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public ProductKafkaProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate, "KafkaTemplate must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper must not be null");
    }

    /**
     * Publishes product data to Kafka.
     * Compliant with SonarQube: No anonymous inner classes, specific exceptions.
     */
    public void sendProduct(ProductDTO productDto) throws JsonProcessingException {
        if (productDto == null) {
            return;
        }

        String productName = productDto.getName() != null ? productDto.getName() : "Unknown";

        try {
            String productJson = this.objectMapper.writeValueAsString(productDto);
            this.kafkaTemplate.send(PRODUCT_UPLOAD_TOPIC, productName, productJson);

            if (log.isInfoEnabled()) {
                log.info("Published product to Kafka topic '{}' with key: {}", PRODUCT_UPLOAD_TOPIC, productName);
            }
        } catch (JsonProcessingException e) {

            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Kafka message production failed for product: " + productName, e);
        }
    }
}