package com.acc.serviceimpl;

import com.acc.dto.ProductDTO;
import com.acc.entity.Product;
import com.acc.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductKafkaConsumerTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private Acknowledgment acknowledgment;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private ProductKafkaConsumer productKafkaConsumer;

    private ProductDTO sampleProductDto;
    private String validJson;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        sampleProductDto = new ProductDTO();
        sampleProductDto.setName("  Modern Laptop  "); // Testing the trim() logic
        sampleProductDto.setPrice(BigDecimal.valueOf(1200.00));
        sampleProductDto.setImages(List.of("url1.jpg", "url2.jpg"));

        validJson = objectMapper.writeValueAsString(sampleProductDto);
    }

    @Test
    @DisplayName("Should save a new product and acknowledge the message")
    void processProduct_Success() {
        // Arrange
        when(productRepository.findByName("Modern Laptop")).thenReturn(Optional.empty());

        // Act
        productKafkaConsumer.processProduct(validJson, acknowledgment);

        // Assert
        verify(productRepository).save(any(Product.class));
        verify(acknowledgment).acknowledge();
    }

    @Test
    @DisplayName("Should skip duplicate product and still acknowledge message")
    void processProduct_DuplicateName_Skipped() {
        // Arrange
        Product existingProduct = new Product();
        existingProduct.setName("Modern Laptop");
        when(productRepository.findByName("Modern Laptop")).thenReturn(Optional.of(existingProduct));

        // Act
        productKafkaConsumer.processProduct(validJson, acknowledgment);

        // Assert
        verify(productRepository, never()).save(any(Product.class));
        verify(acknowledgment).acknowledge(); // Must acknowledge even if skipped
    }

    @Test
    @DisplayName("Should handle IOException (invalid JSON) and acknowledge to prevent infinite retry")
    void processProduct_InvalidJson_Acknowledge() {
        // Arrange
        String invalidJson = "{ \"name\": \"Broken JSON\" "; // Missing closing brace

        // Act
        productKafkaConsumer.processProduct(invalidJson, acknowledgment);

        // Assert
        verify(productRepository, never()).save(any());
        verify(acknowledgment).acknowledge(); // Consumer logic acknowledges invalid JSON
    }

    @Test
    @DisplayName("Should not acknowledge message on critical exception to allow Kafka retry")
    void processProduct_CriticalError_NoAcknowledge() {
        // Arrange
        // Force an exception during the DB call
        when(productRepository.findByName(anyString())).thenThrow(new RuntimeException("DB Connection Lost"));

        // Act
        productKafkaConsumer.processProduct(validJson, acknowledgment);

        // Assert
        verify(acknowledgment, never()).acknowledge(); // Crucial: Don't ACK on retriable errors
    }

    @Test
    @DisplayName("Should verify images list is correctly mapped to entity")
    void processProduct_VerifyImageMapping() {
        // Arrange
        when(productRepository.findByName("Modern Laptop")).thenReturn(Optional.empty());

        // Act
        productKafkaConsumer.processProduct(validJson, acknowledgment);

        // Assert
        verify(productRepository).save(argThat(product ->
                product.getImageUrlsList().size() == 2 &&
                        product.getImageUrlsList().contains("url1.jpg")
        ));
    }
}