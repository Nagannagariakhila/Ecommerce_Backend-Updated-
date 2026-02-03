package com.acc.serviceimpl;

import com.acc.entity.*;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.OrderRepository;
import com.itextpdf.text.DocumentException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        // Setup a mock Order with Customer, Profile, and OrderItems
        sampleOrder = new Order();
        sampleOrder.setOrderCode("ORD123");
        sampleOrder.setStatus("PAID");

        Customer customer = new Customer();
        Profile profile = new Profile();
        profile.setFirstName("John");
        profile.setLastName("Doe");
        profile.setEmail("john.doe@example.com");
        customer.setProfile(profile);
        sampleOrder.setCustomer(customer);

        Address address = new Address();
        address.setStreet("123 Main St");
        address.setCity("New York");
        address.setState("NY");
        address.setZipCode("10001");
        sampleOrder.setShippingAddress(address);

        Product product = new Product();
        product.setName("Laptop");
        product.setDiscountPercentage(10.0);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(1);
        item.setPrice(BigDecimal.valueOf(1000.00));

        sampleOrder.setOrderItems(List.of(item));
    }

    @Test
    @DisplayName("Should generate invoice object with correct discount calculations")
    void shouldGenerateInvoiceSuccessfully() {
        // Arrange
        when(orderRepository.findByOrderCode("ORD123")).thenReturn(Optional.of(sampleOrder));

        // Act
        Invoice result = invoiceService.generateInvoice("ORD123");

        // Assert
        assertNotNull(result);
        assertEquals("INV-ORD123", result.getInvoiceNumber());
        assertEquals("John Doe", result.getCustomerName());

        // Calculation check: 1000 - 10% = 900
        assertEquals(900.0, result.getTotalAmount());
        assertEquals(1, result.getItems().size());
        verify(orderRepository, times(1)).findByOrderCode("ORD123");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when order code is invalid")
    void shouldThrowExceptionForInvalidOrderCode() {
        // Arrange
        when(orderRepository.findByOrderCode("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> invoiceService.generateInvoice("INVALID"));
    }

    @Test
    @DisplayName("Should generate PDF byte array without errors")
    void shouldGeneratePdfInvoiceBytes() throws DocumentException, IOException {
        // Arrange
        when(orderRepository.findByOrderCode("ORD123")).thenReturn(Optional.of(sampleOrder));
        Invoice invoice = invoiceService.generateInvoice("ORD123");

        // Act
        byte[] pdfBytes = invoiceService.generatePdfInvoice(invoice);

        // Assert
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        // Standard PDF header check: first 4 bytes are %PDF
        assertEquals("%PDF", new String(pdfBytes, 0, 4));
    }
}