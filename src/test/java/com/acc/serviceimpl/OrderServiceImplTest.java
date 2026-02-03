package com.acc.serviceimpl;

import com.acc.dto.OrderDTO;
import com.acc.dto.OrderItemDTO;
import com.acc.dto.ProductDTO;
import com.acc.entity.*;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private ProductRepository productRepository;
    @Mock private CartRepository cartRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private PaymentRepository paymentRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Customer sampleCustomer;
    private Product sampleProduct;
    private Address sampleAddress;

    @BeforeEach
    void setUp() {
        sampleCustomer = new Customer();
        sampleCustomer.setId(1L);
        sampleCustomer.setUsername("testUser");

        Profile profile = new Profile();
        profile.setFirstName("John");
        profile.setLastName("Doe");
        sampleCustomer.setProfile(profile);

        sampleProduct = new Product();
        sampleProduct.setId(10L);
        sampleProduct.setName("Laptop");
        sampleProduct.setPrice(BigDecimal.valueOf(1000));
        sampleProduct.setStockQuantity(10);
        sampleProduct.setDiscountPercentage(10.0);

        sampleAddress = new Address();
        sampleAddress.setId(5L);
        sampleAddress.setStreet("Main St");
        sampleAddress.setCity("New York");
        sampleAddress.setState("NY");
        sampleAddress.setZipCode("10001");
    }

    @Test
    @DisplayName("Should create order from cart and selectively clear cart items")
    void createOrderFromCart_Success() {
        Cart cart = new Cart();
        cart.setId(50L);
        cart.setCustomer(sampleCustomer);

        CartItem item = new CartItem();
        item.setProduct(sampleProduct);
        item.setQuantity(2);
        cart.getCartItems().add(item);

        when(cartRepository.findById(50L)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            if (o.getId() == null) o.setId(100L);
            return o;
        });

        OrderDTO result = orderService.createOrderFromCart(50L);

        assertNotNull(result);
        assertEquals(8, sampleProduct.getStockQuantity());
        verify(orderRepository, atLeast(2)).save(any(Order.class));
    }

    @Test
    @DisplayName("Should save order with correct calculations and shipping address")
    void saveOrder_Success() {
        OrderDTO input = new OrderDTO();
        input.setCustomerId(1L);
        input.setAddressId(5L);
        input.setCouponAmount(BigDecimal.valueOf(50));

        OrderItemDTO itemDto = new OrderItemDTO();
        ProductDTO pDto = new ProductDTO();
        pDto.setId(10L);
        itemDto.setProductDetails(pDto);
        itemDto.setQuantity(1);
        input.setOrderItems(List.of(itemDto));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));
        when(addressRepository.findById(5L)).thenReturn(Optional.of(sampleAddress));
        when(productRepository.findById(10L)).thenReturn(Optional.of(sampleProduct));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setId(101L);
            return o;
        });

        OrderDTO result = orderService.saveOrder(input);

        assertNotNull(result);
        assertEquals("ORD", result.getOrderCode().substring(0,3));
        verify(productRepository).save(sampleProduct);
    }

    @Test
    @DisplayName("Should update status and set Payment to COMPLETED when Delivered")
    void updateOrder_StatusDelivered() {
        Order existingOrder = new Order();
        existingOrder.setId(100L);
        existingOrder.setCustomer(sampleCustomer);
        existingOrder.setOrderItems(new ArrayList<>());

        OrderDTO updateDto = new OrderDTO();
        updateDto.setStatus("DELIVERED");
        updateDto.setOrderItems(new ArrayList<>());

        Payment payment = new Payment();
        payment.setId(1L);
        payment.setOrder(existingOrder);
        payment.setStatus("PENDING");

        when(orderRepository.findById(100L)).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(existingOrder);
        when(paymentRepository.findByOrderId(100L)).thenReturn(List.of(payment));


        orderService.updateOrder(100L, updateDto);


        assertEquals("DELIVERED", existingOrder.getStatus());
        assertEquals("COMPLETED", payment.getStatus());
        verify(paymentRepository).save(payment);
    }

    @Test
    @DisplayName("Should restore stock when order is deleted")
    void deleteOrder_Success() {
        Order order = new Order();
        order.setId(100L);
        OrderItem item = new OrderItem();
        item.setProduct(sampleProduct);
        item.setQuantity(3);
        order.addOrderItem(item);

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(100L);

        assertEquals(13, sampleProduct.getStockQuantity());
        verify(productRepository).save(sampleProduct);
        verify(orderRepository).delete(order);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for non-existent order")
    void getOrderById_NotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(999L));
    }
}