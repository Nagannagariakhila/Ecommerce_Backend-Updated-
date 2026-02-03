package com.acc.serviceimpl;

import com.acc.dto.OrderItemDTO;
import com.acc.dto.ProductDTO;
import com.acc.entity.Order;
import com.acc.entity.OrderItem;
import com.acc.entity.Product;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.OrderItemRepository;
import com.acc.repository.OrderRepository;
import com.acc.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderItemServiceImplTest {

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderItemServiceImpl orderItemService;

    private Product sampleProduct;
    private Order sampleOrder;
    private OrderItemDTO inputDto;

    @BeforeEach
    void setUp() {
        // Initialize common Product entity
        sampleProduct = new Product();
        sampleProduct.setId(10L);
        sampleProduct.setName("Test Product");
        sampleProduct.setStockQuantity(100);
        sampleProduct.setPrice(BigDecimal.valueOf(50.0));

        // Initialize common Order entity
        sampleOrder = new Order();
        sampleOrder.setId(100L);

        // Initialize input DTO
        ProductDTO productDto = new ProductDTO();
        productDto.setId(10L);

        inputDto = new OrderItemDTO();
        inputDto.setOrderId(100L);
        inputDto.setQuantity(2);
        inputDto.setProductDetails(productDto);
    }

    @Test
    @DisplayName("Should successfully save OrderItem and update product stock")
    void shouldSaveOrderItemSuccessfully() {
        when(productRepository.findById(10L)).thenReturn(Optional.of(sampleProduct));
        when(orderRepository.findById(100L)).thenReturn(Optional.of(sampleOrder));

        when(orderItemRepository.save(any(OrderItem.class))).thenAnswer(invocation -> {
            OrderItem oi = invocation.getArgument(0);
            oi.setId(1L);
            // Ensure fields are set for convertToDTO call within the service
            oi.setQuantity(inputDto.getQuantity());
            oi.setPrice(sampleProduct.getPrice());
            return oi;
        });

        OrderItemDTO result = orderItemService.saveOrderItem(inputDto);

        assertNotNull(result);
        assertEquals(98, sampleProduct.getStockQuantity());
        assertEquals(2, result.getQuantity());
        verify(productRepository).save(sampleProduct);
        verify(orderItemRepository).save(any(OrderItem.class));
    }

    @Test
    @DisplayName("Should adjust stock correctly on OrderItem update")
    void shouldUpdateStockOnQuantityChange() {
        OrderItem existingItem = createPopulatedOrderItem(1L, 5);

        OrderItemDTO updateDto = new OrderItemDTO();
        updateDto.setQuantity(8); // Increase by 3

        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(existingItem));
        when(orderItemRepository.save(any(OrderItem.class))).thenReturn(existingItem);

        orderItemService.updateOrderItem(1L, updateDto);

        assertEquals(97, sampleProduct.getStockQuantity());
        verify(productRepository).save(sampleProduct);
    }

    @Test
    @DisplayName("Should fetch OrderItem by ID and map all fields correctly")
    void shouldGetOrderItemById() {
        OrderItem existingItem = createPopulatedOrderItem(1L, 1);

        when(orderItemRepository.findByIdWithOrderAndProduct(1L))
                .thenReturn(Optional.of(existingItem));

        OrderItemDTO result = orderItemService.getOrderItemById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1, result.getQuantity());
        assertNotNull(result.getProductDetails());
    }

    @Test
    @DisplayName("Should fetch all items without NullPointerException")
    void shouldGetAllOrderItems() {
        // Fix: Populating the list items avoids NPE in stream mapping
        OrderItem item1 = createPopulatedOrderItem(1L, 5);
        OrderItem item2 = createPopulatedOrderItem(2L, 10);

        when(orderItemRepository.findAllWithOrderAndProduct()).thenReturn(List.of(item1, item2));

        List<OrderItemDTO> results = orderItemService.getAllOrderItems();

        assertFalse(results.isEmpty());
        assertEquals(2, results.size());
        assertEquals(5, results.get(0).getQuantity());
        verify(orderItemRepository).findAllWithOrderAndProduct();
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for missing ID")
    void shouldThrowNotFoundForInvalidId() {
        when(orderItemRepository.findByIdWithOrderAndProduct(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderItemService.getOrderItemById(999L));
    }

    /**
     * Helper method to create a fully populated OrderItem entity.
     * Prevents NPEs in convertToDTO and keeps tests SonarQube compliant.
     */
    private OrderItem createPopulatedOrderItem(Long id, Integer quantity) {
        OrderItem item = new OrderItem();
        item.setId(id);
        item.setQuantity(quantity);
        item.setPrice(sampleProduct.getPrice());
        item.setProduct(sampleProduct);
        item.setOrder(sampleOrder);
        return item;
    }
}