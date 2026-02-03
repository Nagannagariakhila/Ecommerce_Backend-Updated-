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
import com.acc.service.OrderItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    private static final Logger log = LoggerFactory.getLogger(OrderItemServiceImpl.class);


    private static final String RESOURCE_NAME = "OrderItem";
    private static final String NOT_FOUND_MSG = "OrderItem not found with ID: {}";

    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;


    public OrderItemServiceImpl(OrderItemRepository orderItemRepository,
                                ProductRepository productRepository,
                                OrderRepository orderRepository) {
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    private OrderItemDTO convertToDTO(OrderItem orderItem) {
        log.debug("Converting OrderItem entity to DTO for ID: {}", orderItem.getId());
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        dto.setQuantity(orderItem.getQuantity());
        dto.setPrice(orderItem.getPrice());

        if (orderItem.getProduct() != null) {
            Product product = orderItem.getProduct();
            ProductDTO productDto = new ProductDTO();
            productDto.setId(product.getId());
            productDto.setName(product.getName());
            productDto.setDescription(product.getDescription());
            productDto.setCategory(product.getCategory());
            productDto.setImages(product.getImageUrlsList() != null ? product.getImageUrlsList() : List.of());
            productDto.setStockQuantity(product.getStockQuantity());
            productDto.setPrice(product.getPrice());
            dto.setProductDetails(productDto);
        }

        if (orderItem.getOrder() != null) {
            dto.setOrderId(orderItem.getOrder().getId());
        }
        return dto;
    }

    private OrderItem convertToEntity(OrderItemDTO orderItemDTO) {
        log.debug("Converting OrderItem DTO to entity.");
        OrderItem orderItem = new OrderItem();
        orderItem.setQuantity(orderItemDTO.getQuantity());
        return orderItem;
    }

    @Override
    @Transactional
    public OrderItemDTO saveOrderItem(OrderItemDTO orderItemDTO) {
        log.info("Attempting to save new order item for order ID: {}", orderItemDTO.getOrderId());
        ProductDTO productDto = orderItemDTO.getProductDetails();

        if (productDto == null || productDto.getId() == null) {
            throw new IllegalArgumentException("Product ID is required for an order item.");
        }
        if (orderItemDTO.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }

        Product product = productRepository.findById(productDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "Id", productDto.getId()));

        if (product.getStockQuantity() < orderItemDTO.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }

        if (orderItemDTO.getOrderId() == null) {
            throw new IllegalArgumentException("Order ID is required for an order item.");
        }

        Order order = orderRepository.findById(orderItemDTO.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "Id", orderItemDTO.getOrderId()));

        OrderItem orderItem = convertToEntity(orderItemDTO);
        orderItem.setProduct(product);
        orderItem.setPrice(product.getPrice());
        orderItem.setOrder(order);

        product.setStockQuantity(product.getStockQuantity() - orderItemDTO.getQuantity());
        productRepository.save(product);

        OrderItem savedOrderItem = orderItemRepository.save(orderItem);
        return convertToDTO(savedOrderItem);
    }

    @Override
    @Transactional
    public OrderItemDTO updateOrderItem(Long id, OrderItemDTO orderItemDTO) {
        log.info("Attempting to update order item with ID: {}", id);
        OrderItem existingOrderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_MSG, id);
                    return new ResourceNotFoundException(RESOURCE_NAME, "Id", id);
                });

        Integer oldQuantity = existingOrderItem.getQuantity();
        Integer newQuantity = orderItemDTO.getQuantity();

        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }

        Product product = existingOrderItem.getProduct();
        int quantityDifference = oldQuantity - newQuantity;

        if (quantityDifference < 0) {
            int stockToReduce = Math.abs(quantityDifference);
            if (product.getStockQuantity() < stockToReduce) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - stockToReduce);
        } else if (quantityDifference > 0) {
            product.setStockQuantity(product.getStockQuantity() + quantityDifference);
        }

        productRepository.save(product);
        existingOrderItem.setQuantity(newQuantity);
        existingOrderItem.setPrice(product.getPrice());

        OrderItem updatedOrderItem = orderItemRepository.save(existingOrderItem);
        return convertToDTO(updatedOrderItem);
    }

    @Override
    @Transactional
    public void deleteOrderItem(Long id) {
        log.info("Attempting to delete order item with ID: {}", id);
        OrderItem existingOrderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_MSG, id);
                    return new ResourceNotFoundException(RESOURCE_NAME, "Id", id);
                });

        Product product = existingOrderItem.getProduct();
        product.setStockQuantity(product.getStockQuantity() + existingOrderItem.getQuantity());
        productRepository.save(product);

        orderItemRepository.delete(existingOrderItem);
        log.info("Order item with ID {} deleted successfully.", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItemDTO> getAllOrderItems() {
        log.info("Fetching all order items.");

        return orderItemRepository.findAllWithOrderAndProduct().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderItemDTO getOrderItemById(Long id) {
        log.info("Fetching order item with ID: {}", id);
        OrderItem orderItem = orderItemRepository.findByIdWithOrderAndProduct(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_MSG, id);
                    return new ResourceNotFoundException(RESOURCE_NAME, "Id", id);
                });
        return convertToDTO(orderItem);
    }
}