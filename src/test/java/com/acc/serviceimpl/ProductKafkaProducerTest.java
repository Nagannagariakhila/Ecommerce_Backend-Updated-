package com.acc.serviceimpl;

import com.acc.dto.ProductDTO;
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
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductKafkaProducerTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private ProductKafkaProducer productKafkaProducer;

    private ProductDTO sampleProductDto;

    @BeforeEach
    void setUp() {
        sampleProductDto = new ProductDTO();
        sampleProductDto.setId(101L);
        sampleProductDto.setName("Gaming Mouse");
        sampleProductDto.setPrice(BigDecimal.valueOf(49.99));
    }

    @Test
    @DisplayName("Should successfully serialize and send product to Kafka")
    void sendProduct_Success() throws JsonProcessingException {
        productKafkaProducer.sendProduct(sampleProductDto);
        String expectedJson = objectMapper.writeValueAsString(sampleProductDto);
        verify(kafkaTemplate).send(
                "bulk-upload.products",
                "Gaming Mouse",
                expectedJson
        );
    }

    @Test
    @DisplayName("Should throw JsonProcessingException when JSON serialization fails")
    void sendProduct_SerializationFailure() throws JsonProcessingException {
        doThrow(new JsonProcessingException("Simulated Failure") {})
                .when(objectMapper).writeValueAsString(any(ProductDTO.class));
        assertThrows(JsonProcessingException.class, () ->
                productKafkaProducer.sendProduct(sampleProductDto));

        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should verify interaction occurred")
    void sendProduct_LogCheck() throws JsonProcessingException {
        productKafkaProducer.sendProduct(sampleProductDto);
        verify(kafkaTemplate, times(1)).send(anyString(), anyString(), anyString());
    }
}