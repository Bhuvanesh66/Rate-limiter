package com.ratelimiter.example;

/**
 * Mock external service that simulates a paid external resource.
 * In real scenarios, this would be an actual API call (e.g., AWS S3, payment gateway, etc.)
 */
public class ExternalService {
    
    /**
     * Simulates a call to an external paid resource.
     * In production, this could be:
     * - Cloud API call (AWS, Azure, GCP)
     * - Payment processor API
     * - Third-party data provider
     * - etc.
     */
    public String callExternalResource(String customerId, String data) {
        // Simulate actual external call
        System.out.println("External Service: Processing data '" + data + "' for customer " + customerId);
        
        // Simulate some processing time
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return "Result: " + data.toUpperCase();
    }
}
