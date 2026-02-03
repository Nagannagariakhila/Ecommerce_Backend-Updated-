package com.acc.serviceimpl;

import com.acc.dto.ProductDTO;
import com.acc.entity.Product;
import com.acc.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Optional;

@Service
public class ProductKafkaConsumer {


    private static final Logger logger = LoggerFactory.getLogger(ProductKafkaConsumer.class);

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;


    public ProductKafkaConsumer(ProductRepository productRepository) {
        this.productRepository = productRepository;
        this.objectMapper = new ObjectMapper();
    }

    @KafkaListener(topics = "bulk-upload.products", groupId = "product-processor-group", containerFactory = "kafkaListenerContainerFactory")
    @Transactional
    public void processProduct(String message, Acknowledgment acknowledgment) {

        logger.debug("Received message from Kafka: {}", message);

        try {
            ProductDTO productDto = objectMapper.readValue(message, ProductDTO.class);

            String productName = productDto.getName().trim();
            productDto.setName(productName);

            Optional<Product> existingProduct = productRepository.findByName(productName);

            if (existingProduct.isPresent()) {

                logger.warn("Skipped duplicate record: Product name '{}' already exists.", productName);
                acknowledgment.acknowledge();
                return;
            }

            Product newProduct = new Product();
            BeanUtils.copyProperties(productDto, newProduct);
            newProduct.setImageUrlsList(productDto.getImages());

            productRepository.save(newProduct);

            logger.info("New product saved successfully: {}", productName);

            acknowledgment.acknowledge();

        } catch (IOException e) {

            logger.error("Error deserializing message. Skipping invalid JSON: {} - Error: {}", message, e.getMessage());
            acknowledgment.acknowledge();
        } catch (Exception e) {

            logger.error("Critical error processing product from Kafka. Message will retry. Error: ", e);

        }
    }
}