package com.acc.serviceimpl;

import com.acc.dto.OrderDTO;
import com.acc.dto.OrderItemDTO;
import com.acc.dto.ProductDTO;
import com.acc.entity.*;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.*;
import com.acc.service.OrderService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class OrderServiceImpl implements OrderService {

    private static final String RES_ADDRESS = "Address";
    private static final String RES_CUSTOMER = "Customer";
    private static final String RES_PRODUCT = "Product";
    private static final String RES_ORDER = "Order";
    private static final String RES_CART = "Cart";

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_DELIVERED = "DELIVERED";
    private static final String STATUS_COMPLETED = "COMPLETED";

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final PaymentRepository paymentRepository;
    private final OrderServiceImpl self;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CustomerRepository customerRepository,
                            ProductRepository productRepository,
                            CartRepository cartRepository,
                            AddressRepository addressRepository,
                            PaymentRepository paymentRepository,
                            @Lazy OrderServiceImpl self) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.paymentRepository = paymentRepository;
        this.self = self;
    }

    @Override
    @Transactional
    public OrderDTO createOrderFromCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException(RES_CART, "Id", cartId));

        if (cart.getCartItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot create an order from an empty cart.");
        }

        Order order = initOrder(cart.getCustomer());
        processCartItemsToOrder(cart, order);

        Order savedOrder = orderRepository.save(order);
        generateAndSetOrderCode(savedOrder);

        updateCartAfterOrder(cart);
        return convertToDTO(savedOrder);
    }

    @Override
    @Transactional
    public OrderDTO savePartialOrder(Long customerId, OrderDTO orderDTO) {
        orderDTO.setCustomerId(customerId);
        OrderDTO savedOrderDto = self.saveOrder(orderDTO);

        if (savedOrderDto == null) {
            throw new IllegalStateException("Order could not be saved due to an internal state error.");
        }

        return savedOrderDto;
    }

    @Override
    @Transactional
    public OrderDTO saveOrder(OrderDTO orderDTO) {
        Customer customer = customerRepository.findById(orderDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(RES_CUSTOMER, "Id", orderDTO.getCustomerId()));

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(orderDTO.getOrderDate() != null ? orderDTO.getOrderDate() : LocalDateTime.now());
        order.setStatus(orderDTO.getStatus() != null ? orderDTO.getStatus() : STATUS_PENDING);

        setShippingAddress(order, orderDTO.getAddressId());

        if (orderDTO.getOrderItems() == null || orderDTO.getOrderItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }


        BigDecimal couponAmount = orderDTO.getCouponAmount() != null ? orderDTO.getCouponAmount() : BigDecimal.ZERO;
        processOrderItems(order, orderDTO.getOrderItems(), couponAmount);

        Order savedOrder = orderRepository.save(order);
        generateAndSetOrderCode(savedOrder);

        List<Long> productIds = order.getOrderItems().stream()
                .map(item -> item.getProduct().getId())
                .toList();
        clearOrderedItemsFromCart(customer.getId(), productIds);

        return convertToDTO(savedOrder);
    }

    @Override
    @Transactional // Good practice for updates
    public void updateOrderStatus(Long id, String status) {
        // 1. Find the order
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        // 2. Update the status
        order.setStatus(status);

        // 3. Save back to database
        orderRepository.save(order);
    }

    private void processOrderItems(Order order, List<OrderItemDTO> itemDtos, BigDecimal couponAmt) {
        BigDecimal subTotal = BigDecimal.ZERO;
        BigDecimal itemDiscTotal = BigDecimal.ZERO;

        for (OrderItemDTO itemDto : itemDtos) {
            Long productId = itemDto.getProductDetails().getId();
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException(RES_PRODUCT, "Id", productId));

            if (product.getStockQuantity() < itemDto.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = createOrderItem(product, itemDto.getQuantity(), order);
            order.addOrderItem(orderItem);

            subTotal = subTotal.add(orderItem.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
            itemDiscTotal = itemDiscTotal.add(orderItem.getDiscountedPrice());

            updateProductStock(product, itemDto.getQuantity());
        }
        finalizeOrderAmounts(order, subTotal, itemDiscTotal, couponAmt);
    }

    private void generateAndSetOrderCode(Order order) {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String code = String.format("ORD-%s-%03d", datePart, order.getId());
        order.setOrderCode(code);
        orderRepository.save(order);
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderCode(order.getOrderCode());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setDiscountedAmount(order.getDiscountedAmount());
        dto.setCouponAmount(order.getCouponAmount());
        dto.setStatus(order.getStatus());

        mapCustomerToDto(order, dto);
        mapAddressToDto(order, dto);

        dto.setOrderItems(order.getOrderItems() != null ?
                order.getOrderItems().stream().map(this::convertOrderItemToDTO).toList() : new ArrayList<>());

        return dto;
    }

    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        dto.setQuantity(orderItem.getQuantity());
        dto.setPrice(orderItem.getPrice());
        dto.setDiscountPercentage(orderItem.getDiscountPercentage());
        dto.setDiscountedPrice(orderItem.getDiscountedPrice());

        if (orderItem.getProduct() != null) {
            Product product = orderItem.getProduct();
            ProductDTO productDto = new ProductDTO();
            productDto.setId(product.getId());
            productDto.setName(product.getName());
            productDto.setPrice(product.getPrice());

            if (product.getCategory() != null) {
                productDto.setCategoryName(product.getCategory().name());
            }

            dto.setProductDetails(productDto);
        }
        return dto;
    }

    private void clearOrderedItemsFromCart(Long customerId, List<Long> orderedProductIds) {
        cartRepository.findByCustomerId(customerId).ifPresent(cart -> {
            if (cart.getCartItems() != null) {
                Set<Long> productIdsSet = Set.copyOf(orderedProductIds);
                cart.getCartItems().removeIf(item ->
                        item.getProduct() != null && productIdsSet.contains(item.getProduct().getId())
                );
                cartRepository.save(cart);
            }
        });
    }

    private OrderItem createOrderItem(Product product, int quantity, Order order) {
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());
        double discPerc = product.getDiscountPercentage() != null ? product.getDiscountPercentage() : 0.0;
        item.setDiscountPercentage(discPerc);

        BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discAmt = subTotal.multiply(BigDecimal.valueOf(discPerc))
                .divide(BigDecimal.valueOf(100.0), 2, RoundingMode.HALF_UP);
        item.setDiscountedPrice(subTotal.subtract(discAmt));

        item.setOrder(order);
        return item;
    }

    private void finalizeOrderAmounts(Order order, BigDecimal subTotal, BigDecimal itemDiscTotal, BigDecimal couponAmt) {
        order.setDiscountedAmount(itemDiscTotal);
        order.setDiscountAmount(subTotal.subtract(itemDiscTotal));

        BigDecimal coupon = (couponAmt != null) ? couponAmt : BigDecimal.ZERO;
        order.setCouponAmount(coupon);


        BigDecimal finalPayable = itemDiscTotal.subtract(coupon);
        order.setTotalAmount(finalPayable.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : finalPayable);
    }

    private void updateProductStock(Product product, int quantityChange) {
        product.setStockQuantity(product.getStockQuantity() - quantityChange);
        productRepository.save(product);
    }

    private void setShippingAddress(Order order, Long addressId) {
        if (addressId != null) {
            Address address = addressRepository.findById(addressId)
                    .orElseThrow(() -> new ResourceNotFoundException(RES_ADDRESS, "Id", addressId));
            order.setShippingAddress(address);
        }
    }

    private void updateCartAfterOrder(Cart cart) {
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);
    }

    private Order initOrder(Customer customer) {
        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(STATUS_PENDING);
        return order;
    }

    private void mapCustomerToDto(Order order, OrderDTO dto) {
        if (order.getCustomer() != null) {
            dto.setCustomerId(order.getCustomer().getId());
            dto.setCustomerUsername(order.getCustomer().getUsername());
            dto.setCustomerCode(order.getCustomer().getCustomerCode());
            if (order.getCustomer().getProfile() != null) {
                dto.setCustomerFirstName(order.getCustomer().getProfile().getFirstName());
                dto.setCustomerLastName(order.getCustomer().getProfile().getLastName());
            }
        }
    }

    private void mapAddressToDto(Order order, OrderDTO dto) {
        if (order.getShippingAddress() != null) {
            Address addr = order.getShippingAddress();
            dto.setAddressId(addr.getId());
            dto.setShippingAddressString(String.format("%s, %s, %s - %s",
                    addr.getStreet(), addr.getCity(), addr.getState(), addr.getZipCode()));
        }
    }

    private void processCartItemsToOrder(Cart cart, Order order) {
        BigDecimal itemSubTotal = BigDecimal.ZERO;
        BigDecimal itemDiscountedSubTotal = BigDecimal.ZERO;
        List<CartItem> itemsToRemove = new ArrayList<>();

        for (CartItem cartItem : cart.getCartItems()) {
            Product product = cartItem.getProduct();
            if (product != null && product.getStockQuantity() >= cartItem.getQuantity()) {
                OrderItem orderItem = createOrderItem(product, cartItem.getQuantity(), order);
                order.addOrderItem(orderItem);
                itemSubTotal = itemSubTotal.add(orderItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
                itemDiscountedSubTotal = itemDiscountedSubTotal.add(orderItem.getDiscountedPrice());
                updateProductStock(product, cartItem.getQuantity());
                itemsToRemove.add(cartItem);
            }
        }
        if (order.getOrderItems().isEmpty()) {
            throw new IllegalArgumentException("No available products in cart to place order.");
        }


        finalizeOrderAmounts(order, itemSubTotal, itemDiscountedSubTotal, BigDecimal.ZERO);
        cart.getCartItems().removeAll(itemsToRemove);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        return orderRepository.findById(id).map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException(RES_ORDER, "Id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId).stream().map(this::convertToDTO).toList();
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(RES_ORDER, "Id", id));
        order.getOrderItems().forEach(item -> updateProductStock(item.getProduct(), -item.getQuantity()));
        orderRepository.delete(order);
    }

    @Override
    @Transactional
    public OrderDTO updateOrder(Long id, OrderDTO orderDTO) {
        Order existingOrder = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(RES_ORDER, "Id", id));
        updateOrderMetadata(existingOrder, orderDTO);
        existingOrder.getOrderItems().forEach(item -> updateProductStock(item.getProduct(), -item.getQuantity()));
        existingOrder.getOrderItems().clear();

        BigDecimal couponAmount = orderDTO.getCouponAmount() != null ? orderDTO.getCouponAmount() : BigDecimal.ZERO;
        processOrderItems(existingOrder, orderDTO.getOrderItems(), couponAmount);

        handleStatusChange(existingOrder, orderDTO.getStatus());
        return convertToDTO(orderRepository.save(existingOrder));
    }

    private void updateOrderMetadata(Order order, OrderDTO dto) {
        if (dto.getCustomerId() != null && !order.getCustomer().getId().equals(dto.getCustomerId())) {
            Customer c = customerRepository.findById(dto.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException(RES_CUSTOMER, "Id", dto.getCustomerId()));
            order.setCustomer(c);
        }
        if (dto.getOrderDate() != null) order.setOrderDate(dto.getOrderDate());
        setShippingAddress(order, dto.getAddressId());
    }

    private void handleStatusChange(Order order, String newStatus) {
        if (newStatus != null && !newStatus.isEmpty()) {
            order.setStatus(newStatus);
            paymentRepository.findByOrderId(order.getId()).stream().findFirst().ifPresent(p -> {
                p.setAmount(order.getTotalAmount());
                if (STATUS_DELIVERED.equalsIgnoreCase(newStatus)) {
                    p.setStatus(STATUS_COMPLETED);
                }
                paymentRepository.save(p);
            });
        }
    }
}