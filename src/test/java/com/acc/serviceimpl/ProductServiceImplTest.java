package com.acc.serviceimpl;

import com.acc.dto.BulkUploadResponse;
import com.acc.dto.ProductDTO;
import com.acc.entity.Category;
import com.acc.entity.Product;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.CartItemRepository;
import com.acc.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;
    private static final String TOPIC = "bulk-upload.products";

    @BeforeEach
    void setUp() {
        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setName("Organic Milk");
        sampleProduct.setCategory(Category.DAIRY);
        sampleProduct.setPrice(BigDecimal.valueOf(3.50));
        sampleProduct.setImageUrlsList(List.of("milk1.jpg"));
    }

    @Nested
    @DisplayName("Bulk Upload Scenarios")
    class BulkUploadTests {

        @Test
        @DisplayName("Scenario: Valid CSV - Should process and send to Kafka")
        void saveProductsFromCsv_Success() {
            String csvContent = "Header\nMilk,Fresh Milk,3.50,0,10,m1.jpg,DAIRY,ACTIVE";
            MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

            when(productRepository.findAll()).thenReturn(Collections.emptyList());

            // Use assertDoesNotThrow to handle the checked IOException without declaring it
            BulkUploadResponse response = assertDoesNotThrow(() -> productService.saveProductsFromCsv(file));

            assertAll("Verify counts and Kafka interaction",
                    () -> assertEquals(1, response.getTotalRecordsProcessed()),
                    () -> assertEquals(1, response.getRecordsAdded()),
                    () -> verify(kafkaTemplate, times(1)).send(eq(TOPIC), anyString(), anyString())
            );
        }

        @Test
        @DisplayName("Scenario: Unsupported Category - Should result in IllegalStateException")
        void saveProductsFromCsv_InvalidCategory() {
            String csvContent = "Header\nLaptop,Gaming,1200,0,5,l1.jpg,ELECTRONICS,ACTIVE";
            MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

            when(productRepository.findAll()).thenReturn(Collections.emptyList());

            assertThrows(IllegalStateException.class, () -> productService.saveProductsFromCsv(file));
        }

        @Test
        @DisplayName("Scenario: Duplicate Record - Should skip and update skipped count")
        void saveProductsFromCsv_DuplicateSkip() {
            String csvContent = "Header\nOrganic Milk,Fresh,3.50,0,10,m1.jpg,DAIRY,ACTIVE";
            MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

            when(productRepository.findAll()).thenReturn(List.of(sampleProduct));

            BulkUploadResponse response = assertDoesNotThrow(() -> productService.saveProductsFromCsv(file));

            assertAll("Verify skip logic",
                    () -> assertEquals(1, response.getTotalRecordsProcessed()),
                    () -> assertEquals(1, response.getRecordsSkipped()),
                    () -> verify(kafkaTemplate, never()).send(any(), any(), any())
            );
        }

        @Test
        @DisplayName("Scenario: Row too short - Should skip row")
        void saveProductsFromCsv_ShortRow() {
            String csvContent = "Header\nInvalid,Row";
            MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

            when(productRepository.findAll()).thenReturn(Collections.emptyList());

            BulkUploadResponse response = assertDoesNotThrow(() -> productService.saveProductsFromCsv(file));

            assertAll("Verify short row handling",
                    () -> assertEquals(1, response.getTotalRecordsProcessed()),
                    () -> assertEquals(1, response.getRecordsSkipped())
            );
        }
    }

    @Nested
    @DisplayName("CRUD Operations")
    class CrudTests {

        @Test
        @DisplayName("Scenario: Delete Product - Should delete dependencies first")
        void deleteProduct_Success() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            productService.deleteProduct(1L);

            verify(cartItemRepository).deleteByProduct(sampleProduct);
            verify(productRepository).delete(sampleProduct);
        }

        @Test
        @DisplayName("Scenario: Get Product By ID - Success")
        void getProduct_Success() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            ProductDTO result = productService.getProductByProductId(1L);

            assertNotNull(result);
            assertEquals("Organic Milk", result.getName());
        }

        @Test
        @DisplayName("Scenario: Get Product By ID - Resource Not Found")
        void getProduct_NotFound() {
            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> productService.getProductByProductId(99L));
        }

        @Test
        @DisplayName("Scenario: Update Product - Success")
        void updateProduct_Success() {
            ProductDTO updateDto = new ProductDTO();
            updateDto.setName("Updated Milk");
            updateDto.setImages(List.of("updated.jpg"));

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

            ProductDTO result = productService.updateProduct(updateDto, 1L);

            assertEquals("Updated Milk", result.getName());
            verify(productRepository).save(any(Product.class));
        }
    }
}