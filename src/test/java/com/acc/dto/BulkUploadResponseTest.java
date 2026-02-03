package com.acc.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BulkUploadResponseTest {

    @Test
    @DisplayName("Test Parameterized Constructor - Should map all fields correctly")
    void testParameterizedConstructor() {
        // Arrange
        String message = "Upload completed";
        int total = 100;
        int added = 95;
        int skipped = 5;
        List<String> details = Arrays.asList("Row 2: Invalid format", "Row 10: Duplicate");

        // Act
        BulkUploadResponse response = new BulkUploadResponse(message, total, added, skipped, details);

        // Assert
        assertAll("Verify constructor mapping",
                () -> assertEquals(message, response.getMessage()),
                () -> assertEquals(total, response.getTotalRecordsProcessed()),
                () -> assertEquals(added, response.getRecordsAdded()),
                () -> assertEquals(skipped, response.getRecordsSkipped()),
                () -> assertEquals(details, response.getSkippedRecordsDetails()),
                () -> assertEquals(2, response.getSkippedRecordsDetails().size())
        );
    }

    @Test
    @DisplayName("Test Getters and Setters - Should update and retrieve values")
    void testGettersAndSetters() {
        // Arrange
        BulkUploadResponse response = new BulkUploadResponse();
        List<String> details = Arrays.asList("Error detail");

        // Act
        response.setMessage("Processing");
        response.setTotalRecordsProcessed(50);
        response.setRecordsAdded(40);
        response.setRecordsSkipped(10);
        response.setSkippedRecordsDetails(details);

        // Assert
        assertAll("Verify individual property updates",
                () -> assertEquals("Processing", response.getMessage()),
                () -> assertEquals(50, response.getTotalRecordsProcessed()),
                () -> assertEquals(40, response.getRecordsAdded()),
                () -> assertEquals(10, response.getRecordsSkipped()),
                () -> assertEquals(details, response.getSkippedRecordsDetails())
        );
    }

    @Test
    @DisplayName("Test Default Constructor - Should initialize with default Java values")
    void testDefaultConstructor() {
        // Act
        BulkUploadResponse response = new BulkUploadResponse();

        // Assert
        assertAll("Verify default state",
                () -> assertNull(response.getMessage()),
                () -> assertEquals(0, response.getTotalRecordsProcessed()),
                () -> assertEquals(0, response.getRecordsAdded()),
                () -> assertEquals(0, response.getRecordsSkipped()),
                () -> assertNull(response.getSkippedRecordsDetails())
        );
    }
}