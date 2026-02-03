package com.acc.service;

import java.util.UUID;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import com.razorpay.*;

@Service
public class RazorpayService {

    // Test Keys provided in your snippet
    private static final String KEY_ID = "rzp_test_RFNLCCDDkhQcUC";
    private static final String KEY_SECRET = "gbYPLOpK4KRQUZoNGHBa5Thc";

    /**
     * Converts Rupees to Paise and creates the Order ID.
     */
    public String createOrder(double amountInRupees) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(KEY_ID, KEY_SECRET);

        JSONObject orderRequest = new JSONObject();

        // CONVERSION: 382.50 Rupees becomes 38250 Paise
        // Math.round handles floating point precision issues.
        long amountInPaise = Math.round(amountInRupees * 100);

        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");

        // Receipt must be unique and under 40 characters
        String receiptId = "txn_" + UUID.randomUUID().toString().substring(0, 8);
        orderRequest.put("receipt", receiptId);

        log.info("Creating Razorpay Order with amount in Paise: {}", amountInPaise);

        Order order = razorpayClient.orders.create(orderRequest);
        return order.toString();
    }

    // Helper for internal logging (Optional)
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RazorpayService.class);
}