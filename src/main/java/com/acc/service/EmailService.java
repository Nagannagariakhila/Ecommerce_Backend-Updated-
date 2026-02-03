package com.acc.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);


    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Value("${mailtrap.api.url}")
    private String mailtrapApiUrl;

    @Value("${mailtrap.api.token}")
    private String mailtrapApiToken;

    @Value("${mailtrap.from.email}")
    private String fromEmail;

    private final RestTemplate restTemplate;

    public EmailService() {
        this.restTemplate = new RestTemplate();
    }

    public void sendEmail(String to, String subject, String body) {
        log.info("Preparing to send email to: {}", to);
        log.info("Email Content / OTP Code: {}", body);
        try {
            // Log entry point for debugging
            logger.debug("Attempting to send email to: {}", to);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + mailtrapApiToken);

            Map<String, Object> from = new HashMap<>();
            from.put("email", fromEmail);

            Map<String, String> toRecipient = new HashMap<>();
            toRecipient.put("email", to);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("from", from);
            requestBody.put("to", Collections.singletonList(toRecipient));
            requestBody.put("subject", subject);
            requestBody.put("text", body);
            requestBody.put("category", "OTP");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(mailtrapApiUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {

                logger.info("Email sent successfully to {}", to);
            } else {

                logger.warn("Failed to send email to {}. Status code: {}. Response: {}",
                        to, response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {

            logger.error("Exception occurred while sending email to {}: {}", to, e.getMessage(), e);
        }
    }
}