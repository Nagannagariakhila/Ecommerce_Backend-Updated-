package com.acc.serviceimpl;

import com.acc.dto.PaymentDTO;
import com.acc.entity.Order;
import com.acc.entity.Payment;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.OrderRepository;
import com.acc.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private OrderRepository orderRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Order sampleOrder;
    private Payment samplePayment;

    @BeforeEach
    void setUp() {
        // Fix for NPE: Manually inject the service into its 'self' proxy field
        ReflectionTestUtils.setField(paymentService, "self", paymentService);

        sampleOrder = new Order();
        sampleOrder.setId(500L);

        samplePayment = new Payment();
        samplePayment.setId(1L);
        samplePayment.setAmount(BigDecimal.valueOf(100.00));
        samplePayment.setPaymentMethod("CREDIT_CARD");
        samplePayment.setStatus("PENDING");
        samplePayment.setOrder(sampleOrder);
        samplePayment.setPaymentDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should save payment successfully when valid DTO is provided")
    void savePayment_Success() {
        PaymentDTO dto = createPaymentDTO();
        when(orderRepository.findById(500L)).thenReturn(Optional.of(sampleOrder));
        when(paymentRepository.save(any(Payment.class))).thenReturn(samplePayment);

        PaymentDTO result = paymentService.savePayment(dto);

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when amount is zero or negative")
    void savePayment_InvalidAmount() {
        PaymentDTO dto = createPaymentDTO();
        dto.setAmount(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> paymentService.savePayment(dto));
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when payment method is empty")
    void savePayment_MissingMethod() {
        PaymentDTO dto = createPaymentDTO();
        dto.setPaymentMethod("");

        assertThrows(IllegalArgumentException.class, () -> paymentService.savePayment(dto));
    }

    @Test
    @DisplayName("Should fetch payment by ID correctly")
    void getPaymentById_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(samplePayment));

        PaymentDTO result = paymentService.getPaymentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    @DisplayName("Should update payment details successfully")
    void updatePayment_Success() {
        PaymentDTO updateDto = new PaymentDTO();
        updateDto.setStatus("SUCCESS");
        updateDto.setAmount(BigDecimal.valueOf(200.0));

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(samplePayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(samplePayment);

        PaymentDTO result = paymentService.updatePayment(1L, updateDto);

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(200.0), samplePayment.getAmount());
        assertEquals("SUCCESS", samplePayment.getStatus());
    }

    @Test
    @DisplayName("Should delete payment if it exists")
    void deletePayment_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(samplePayment));

        paymentService.deletePayment(1L);

        verify(paymentRepository).delete(samplePayment);
    }

    @Test
    @DisplayName("Should update status via internal transaction method (Proxy Pattern)")
    void updatePaymentStatus_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(samplePayment));
        when(paymentRepository.saveAndFlush(any(Payment.class))).thenReturn(samplePayment);

        PaymentDTO result = paymentService.updatePaymentStatus(1L, "COMPLETED");

        assertEquals("COMPLETED", result.getStatus());
        verify(paymentRepository).saveAndFlush(samplePayment);
    }

    @Test
    @DisplayName("Should throw Exception when internal status update has empty status")
    void updatePaymentStatusInternal_EmptyStatus() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(samplePayment));

        assertThrows(IllegalArgumentException.class, () ->
                paymentService.updatePaymentStatusInternal(1L, "  "));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for non-existent payment")
    void getPaymentById_NotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> paymentService.getPaymentById(99L));
    }

    @Test
    @DisplayName("Should fetch all payments correctly")
    void getAllPayments_Success() {
        when(paymentRepository.findAll()).thenReturn(List.of(samplePayment));

        List<PaymentDTO> results = paymentService.getAllPayments();

        assertEquals(1, results.size());
        verify(paymentRepository).findAll();
    }

    private PaymentDTO createPaymentDTO() {
        PaymentDTO dto = new PaymentDTO();
        dto.setAmount(BigDecimal.valueOf(100.0));
        dto.setPaymentMethod("CREDIT_CARD");
        dto.setOrderId(500L);
        return dto;
    }
}