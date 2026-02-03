package com.acc.controller;

import com.acc.dto.PaymentDTO;
import com.acc.service.PaymentQrCodeService;
import com.acc.service.PaymentService;
import com.acc.service.RazorpayService;
import com.google.zxing.WriterException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:4200")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final RazorpayService razorpayService;
    private final PaymentService paymentService;
    private final PaymentQrCodeService paymentQrCodeService;

    public PaymentController(@NonNull RazorpayService razorpayService,
                             @NonNull PaymentService paymentService,
                             @NonNull PaymentQrCodeService paymentQrCodeService) {
        this.razorpayService = Objects.requireNonNull(razorpayService, "razorpayService must not be null");
        this.paymentService = Objects.requireNonNull(paymentService, "paymentService must not be null");
        this.paymentQrCodeService = Objects.requireNonNull(paymentQrCodeService, "paymentQrCodeService must not be null");
    }

    @GetMapping(value = "/generate-qr-code", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generateQrCodeForPayment(
            @RequestParam String orderCode,
            @RequestParam double amount,
            @RequestParam String receiverName) throws WriterException, IOException {

        log.info("Generating QR code for order: {} with amount: {}", orderCode, amount);

        byte[] qrCode = paymentQrCodeService.generateUpiQrCode(
                receiverName,
                "your_upi_id@bank",
                amount,
                orderCode,
                300,
                300
        );

        return ResponseEntity.ok(qrCode);
    }

    /**
     * Receives amount in Rupees from Frontend and creates Razorpay Order.
     */
    @PostMapping("/create-order")
    public ResponseEntity<String> createOrder(@RequestParam("amount") BigDecimal amount) {
        try {
            log.info("Incoming amount from frontend: ₹{}", amount);
            String razorpayOrder = razorpayService.createOrder(amount.doubleValue());
            return ResponseEntity.ok(razorpayOrder);
        } catch (Exception e) {
            log.error("Failed to create Razorpay order: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<PaymentDTO> createPayment(@Validated @RequestBody PaymentDTO paymentDTO) {
        try {
            // Replaced System.out with log.debug for better trace management
            log.debug("Received paymentDTO for creation: {}", paymentDTO);
            PaymentDTO savedPayment = paymentService.savePayment(paymentDTO);
            return new ResponseEntity<>(savedPayment, HttpStatus.CREATED);
        } catch (Exception e) {
            // Replaced e.printStackTrace() with structured logging
            log.error("Error creating payment for DTO {}: {}", paymentDTO, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        log.info("Fetching payment details for ID: {}", id);
        PaymentDTO paymentDTO = paymentService.getPaymentById(id);
        return new ResponseEntity<>(paymentDTO, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        log.info("Fetching all payment records.");
        List<PaymentDTO> payments = paymentService.getAllPayments();
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentDTO> updatePayment(@PathVariable Long id,
                                                    @Validated @RequestBody PaymentDTO paymentDTO) {
        log.info("Updating payment ID: {}", id);
        PaymentDTO updatedPayment = paymentService.updatePayment(id, paymentDTO);
        return new ResponseEntity<>(updatedPayment, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        log.info("Deleting payment ID: {}", id);
        paymentService.deletePayment(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PaymentDTO> updatePaymentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request
    ) {
        String status = request.get("status");
        log.info("Updating status for payment ID: {} to {}", id, status);
        PaymentDTO updated = paymentService.updatePaymentStatus(id, status);
        return ResponseEntity.ok(updated);
    }
}