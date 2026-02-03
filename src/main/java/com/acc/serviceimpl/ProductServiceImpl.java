package com.acc.serviceimpl;

import com.acc.dto.BulkUploadResponse;
import com.acc.dto.ProductDTO;
import com.acc.elasticsearch.entity.ProductDocument;
import com.acc.entity.Category;
import com.acc.entity.Product;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.CartItemRepository;
import com.acc.repository.ProductRepository;
import com.acc.service.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final String PRODUCT_UPLOAD_TOPIC = "bulk-upload.products";
    private static final String PRODUCT_RESOURCE_NAME = "Product";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public ProductServiceImpl(ProductRepository productRepository,
                              CartItemRepository cartItemRepository,
                              KafkaTemplate<String, String> kafkaTemplate) {
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    private ProductDTO convertToDto(Product product) {
        if (log.isDebugEnabled()) {
            log.debug("Converting product entity to DTO: {}", product.getId());
        }
        ProductDTO dto = new ProductDTO();
        BeanUtils.copyProperties(product, dto);
        dto.setImages(product.getImageUrlsList());
        dto.setDiscountedPrice(product.getDiscountedPrice());
        return dto;
    }

    private Product convertToEntity(ProductDTO productDto) {
        if (log.isDebugEnabled()) {
            log.debug("Converting product DTO to entity: {}", productDto.getName());
        }
        Product product = new Product();
        BeanUtils.copyProperties(productDto, product);
        product.setImageUrlsList(productDto.getImages());
        return product;
    }

    @Override
    @Transactional
    public ProductDTO addProduct(ProductDTO productDto) {
        log.info("Adding a new product: {}", productDto.getName());
        Product product = convertToEntity(productDto);
        product.setId(null);
        Product savedProduct = productRepository.save(product);
        return convertToDto(savedProduct);
    }

    @Override
    @Transactional
    public ProductDTO updateProduct(ProductDTO productDto, Long productId) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_RESOURCE_NAME, "ID", productId));

        BeanUtils.copyProperties(productDto, existingProduct);
        existingProduct.setImageUrlsList(productDto.getImages());
        return convertToDto(productRepository.save(existingProduct));
    }

    @Override
    public ProductDTO getProductByProductId(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_RESOURCE_NAME, "ID", productId));
        return convertToDto(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_RESOURCE_NAME, "ID", productId));
        cartItemRepository.deleteByProduct(product);
        productRepository.delete(product);
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    @Transactional
    public BulkUploadResponse saveProductsFromCsv(MultipartFile file) throws IOException {
        log.info("Starting bulk upload from file: {}", file.getOriginalFilename());

        Set<String> existingUniqueKeys = productRepository.findAll().stream()
                .map(p -> (p.getName().trim() + "::" + p.getCategory().name()).toLowerCase())
                .collect(Collectors.toCollection(HashSet::new));

        int totalRecords = 0;
        int publishedCount = 0;

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
             CSVReader csvReader = new CSVReader(reader)) {

            csvReader.readNext(); // Skip header row

            String[] row;
            while ((row = csvReader.readNext()) != null) {
                totalRecords++;
                if (processRow(row, existingUniqueKeys)) {
                    publishedCount++;
                }
            }
        } catch (CsvValidationException e) {
            throw new IOException(String.format("CSV validation error in file: %s at line: %d",
                    file.getOriginalFilename(), e.getLineNumber()), e);
        }

        String statusMsg = String.format("Processed %d, Published %d", totalRecords, publishedCount);
        return new BulkUploadResponse(statusMsg, totalRecords, publishedCount, (totalRecords - publishedCount), null);
    }

    private boolean processRow(String[] row, Set<String> keys) {
        if (row.length < 8 || row[0] == null || row[0].isBlank()) {
            log.warn("Skipping invalid CSV row: insufficient columns or empty name.");
            return false;
        }

        String productName = row[0].trim();
        try {
            Category category = Category.valueOf(row[6].trim().toUpperCase());
            String uniqueKey = (productName + "::" + category.name()).toLowerCase();

            if (keys.contains(uniqueKey)) {
                if (log.isDebugEnabled()) {
                    log.debug("Skipping duplicate product: {}", uniqueKey);
                }
                return false;
            }

            ProductDTO dto = mapRowToDto(row, productName, category);
            String productJson = objectMapper.writeValueAsString(dto);

            kafkaTemplate.send(PRODUCT_UPLOAD_TOPIC, productName, productJson);
            keys.add(uniqueKey);
            return true;

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(String.format("Invalid category '%s' provided for product '%s'", row[6], productName), e);
        } catch (JsonProcessingException e) {
            // FIXED: Specifically catching and rethrowing with context to satisfy "Log or Rethrow"
            throw new IllegalStateException(String.format("Failed to serialize ProductDTO to JSON for product: %s", productName), e);
        } catch (Exception e) {
            throw new IllegalStateException(String.format("Unexpected error processing CSV row for product '%s'. Data: %s",
                    productName, Arrays.toString(row)), e);
        }
    }

    private ProductDTO mapRowToDto(String[] row, String name, Category category) {
        ProductDTO dto = new ProductDTO();
        dto.setName(name);
        dto.setDescription(row[1].trim());
        dto.setPrice(new BigDecimal(row[2].trim().replaceAll("[^\\d.]", "")));
        dto.setDiscountPercentage(row[3].isBlank() ? 0.0 : Double.parseDouble(row[3]));
        dto.setStockQuantity(Integer.parseInt(row[4].trim()));
        dto.setImages(Arrays.stream(row[5].split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList());
        dto.setCategory(category);
        dto.setActive("ACTIVE".equalsIgnoreCase(row[7].trim()));
        return dto;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }

    @Override
    public List<ProductDocument> searchProducts(String query) {
        return Collections.emptyList();
    }

    @Override
    public List<ProductDocument> searchProductsByCategory(String categoryName, String query) {
        return Collections.emptyList();
    }
}