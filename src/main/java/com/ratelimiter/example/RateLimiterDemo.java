package com.ratelimiter.example;

import com.ratelimiter.algorithms.FixedWindowCounter;
import com.ratelimiter.algorithms.SlidingWindowCounter;
import com.ratelimiter.core.RateLimiter;
import com.ratelimiter.exceptions.RateLimitExceededException;
import com.ratelimiter.storage.InMemoryStore;
import com.ratelimiter.storage.Store;

/**
 * Main demonstration of the Rate Limiter System.
 * 
 * This example shows:
 * 1. How to configure rate limiting
 * 2. How to switch between algorithms without changing business logic
 * 3. How to integrate with business services
 * 4. How to handle rate limit exceptions
 * 5. Comparison between algorithms
 */
public class RateLimiterDemo {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║          Pluggable Rate Limiting System - Demonstration                      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");

        // Create external service and store
        ExternalService externalService = new ExternalService();

        // Demo 1: Using Fixed Window Counter
        System.out.println("\n\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ DEMO 1: Fixed Window Counter Algorithm                                     │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘");
        demoFixedWindowCounter(externalService);

        // Demo 2: Using Sliding Window Counter
        System.out.println("\n\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ DEMO 2: Sliding Window Counter Algorithm                                   │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘");
        demoSlidingWindowCounter(externalService);

        // Demo 3: Switching algorithms without changing business logic
        System.out.println("\n\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ DEMO 3: Algorithm Switching (Pluggable Design)                             │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘");
        demoAlgorithmSwitching(externalService);

        // Demo 4: Multiple rate limiting keys
        System.out.println("\n\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ DEMO 4: Different Rate Limiting Keys (Customer, Tenant, API Key)          │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘");
        demoMultipleKeys(externalService);

        System.out.println("\n\n✓ All demonstrations completed successfully!");
    }

    /**
     * Demo 1: Fixed Window Counter Algorithm
     * Shows burst behavior at window boundaries
     */
    private static void demoFixedWindowCounter(ExternalService externalService) {
        System.out.println("\nConfiguration: 5 requests per 10 seconds (for demo purposes)");
        System.out.println("Limit Key: customer_T1");

        Store store = new InMemoryStore();
        RateLimiter rateLimiter = new FixedWindowCounter(store);

        DataProcessingService service = new DataProcessingService(rateLimiter, externalService);

        // Make requests within the limit
        for (int i = 1; i <= 5; i++) {
            try {
                service.processData("customer_T1", "data_" + i, 5);
            } catch (RateLimitExceededException e) {
                System.out.println("Rate limit exceeded: " + e.getMessage());
            }
        }

        // 6th request should be denied
        System.out.println("\n--- Attempting 6th request (should be denied) ---");
        try {
            service.processData("customer_T1", "data_6", 5);
        } catch (RateLimitExceededException e) {
            System.out.println("✓ Correctly rejected: " + e.getMessage());
        }
    }

    /**
     * Demo 2: Sliding Window Counter Algorithm
     * Shows smoother rate limiting behavior
     */
    private static void demoSlidingWindowCounter(ExternalService externalService) {
        System.out.println("\nConfiguration: 5 requests per 10 seconds");
        System.out.println("Limit Key: customer_T2");

        Store store = new InMemoryStore();
        RateLimiter rateLimiter = new SlidingWindowCounter(store);

        DataProcessingService service = new DataProcessingService(rateLimiter, externalService);

        // Make requests within the limit
        for (int i = 1; i <= 5; i++) {
            try {
                service.processData("customer_T2", "data_" + i, 5);
            } catch (RateLimitExceededException e) {
                System.out.println("Rate limit exceeded: " + e.getMessage());
            }
        }

        // 6th request should be denied
        System.out.println("\n--- Attempting 6th request (should be denied) ---");
        try {
            service.processData("customer_T2", "data_6", 5);
        } catch (RateLimitExceededException e) {
            System.out.println("✓ Correctly rejected: " + e.getMessage());
        }
    }

    /**
     * Demo 3: Pluggable design - switch algorithms without changing business logic
     * This is the key feature of the design!
     */
    private static void demoAlgorithmSwitching(ExternalService externalService) {
        System.out.println("\nKey Insight: Business logic remains the same!");
        System.out.println("Only the rate limiter implementation changes.\n");

        Store store1 = new InMemoryStore();
        Store store2 = new InMemoryStore();

        // Same business logic, different algorithms
        RateLimiter algorithm1 = new FixedWindowCounter(store1);
        RateLimiter algorithm2 = new SlidingWindowCounter(store2);

        System.out.println("Using: " + algorithm1.getAlgorithmName());
        DataProcessingService service1 = new DataProcessingService(algorithm1, externalService);
        try {
            service1.processData("test_customer", "data_1", 2);
            service1.processData("test_customer", "data_2", 2);
            service1.processData("test_customer", "data_3", 2); // Should fail
        } catch (RateLimitExceededException ignored) {
        }

        System.out.println("\n--- SWITCHING ALGORITHM (No code changes needed!) ---\n");

        System.out.println("Using: " + algorithm2.getAlgorithmName());
        DataProcessingService service2 = new DataProcessingService(algorithm2, externalService);
        try {
            service2.processData("test_customer", "data_1", 2);
            service2.processData("test_customer", "data_2", 2);
            service2.processData("test_customer", "data_3", 2); // Should fail
        } catch (RateLimitExceededException ignored) {
        }

        System.out.println("\n✓ Same business logic works with both algorithms!");
    }

    /**
     * Demo 4: Multiple rate limiting keys
     * Shows how different customers/tenants can have independent rate limits
     */
    private static void demoMultipleKeys(ExternalService externalService) {
        System.out.println("\nScenario: Different customers with independent rate limits");
        System.out.println("Customer_A: 3 requests per window");
        System.out.println("Customer_B: 2 requests per window");
        System.out.println("Customer_C: 4 requests per window\n");

        Store store = new InMemoryStore();
        RateLimiter rateLimiter = new FixedWindowCounter(store);
        DataProcessingService service = new DataProcessingService(rateLimiter, externalService);

        // Customer A: 3 requests allowed
        System.out.println("--- Customer A (limit: 3) ---");
        for (int i = 1; i <= 4; i++) {
            try {
                service.processData("customer_A", "data_" + i, 3);
            } catch (RateLimitExceededException e) {
                System.out.println("✓ Customer A hit limit on request " + i);
                break;
            }
        }

        // Customer B: 2 requests allowed (different limit!)
        System.out.println("\n--- Customer B (limit: 2) ---");
        for (int i = 1; i <= 3; i++) {
            try {
                service.processData("customer_B", "data_" + i, 2);
            } catch (RateLimitExceededException e) {
                System.out.println("✓ Customer B hit limit on request " + i);
                break;
            }
        }

        // Customer C: 4 requests allowed
        System.out.println("\n--- Customer C (limit: 4) ---");
        for (int i = 1; i <= 5; i++) {
            try {
                service.processData("customer_C", "data_" + i, 4);
            } catch (RateLimitExceededException e) {
                System.out.println("✓ Customer C hit limit on request " + i);
                break;
            }
        }

        System.out.println("\n✓ Each customer has independent rate limit tracking!");
    }
}
