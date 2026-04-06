package com.ratelimiter.example;

import com.ratelimiter.core.RateLimiter;
import com.ratelimiter.core.RateLimiterConfig;
import com.ratelimiter.core.RateLimitResult;
import com.ratelimiter.exceptions.RateLimitExceededException;

/**
 * Business logic service that uses the rate limiter to control external API calls.
 * 
 * This demonstrates the key requirement:
 * "Rate limiting should be applied only at the point where the system
 *  is about to call the external resource, not for incoming client API itself."
 * 
 * Workflow:
 * 1. Client calls this API
 * 2. Business logic runs first
 * 3. If no external call is needed, skip rate limiting
 * 4. If external call is needed:
 *    a. Check with rate limiter
 *    b. If allowed -> make external call
 *    c. If denied -> reject request with graceful error
 */
public class DataProcessingService {
    private final RateLimiter rateLimiter;
    private final ExternalService externalService;
    private final boolean shouldCallExternal;

    public DataProcessingService(RateLimiter rateLimiter, ExternalService externalService) {
        this.rateLimiter = rateLimiter;
        this.externalService = externalService;
        this.shouldCallExternal = true;
    }

    /**
     * Main API endpoint that processes data for a customer.
     * This shows the complete flow with rate limiting.
     *
     * @param customerId - identifier for rate limiting (can be customer, tenant, API key, etc.)
     * @param data - data to process
     * @param requestsPerMinute - configured limit for this customer
     * @return processed result
     * @throws RateLimitExceededException if rate limit is exceeded
     */
    public String processData(String customerId, String data, long requestsPerMinute) {
        // Step 1: Business logic
        System.out.println("\n=== Processing request for customer: " + customerId + " ===");
        System.out.println("Data to process: " + data);

        // Validate input (example of business logic)
        if (data == null || data.isEmpty()) {
            return "Error: Data cannot be empty";
        }

        // Step 2: Check if external call is needed
        if (!shouldCallExternal) {
            System.out.println("No external call needed - returning cached result");
            return "Cached result for: " + data;
        }

        // Step 3: Check rate limit BEFORE calling external service
        RateLimiterConfig config = new RateLimiterConfig.Builder()
                .perMinute(requestsPerMinute)
                .key(customerId)
                .build();

        RateLimitResult result = rateLimiter.allowRequest(config);

        System.out.println("Rate Limit Check: " + result);

        if (!result.isAllowed()) {
            // Rate limit exceeded
            long resetTimeSeconds = result.getResetTimeMs() / 1000;
            String errorMsg = "Rate limit exceeded. Reset in " + resetTimeSeconds + " seconds";
            System.out.println("ERROR: " + errorMsg);
            throw new RateLimitExceededException(
                    errorMsg,
                    customerId,
                    result.getResetTimeMs(),
                    result.getTokensRemaining()
            );
        }

        // Step 4: Make the external call if allowed
        System.out.println("Making external API call...");
        String externalResult = externalService.callExternalResource(customerId, data);
        System.out.println("External service returned: " + externalResult);

        return externalResult;
    }

    /**
     * Alternative API that shows when external call is NOT needed.
     * Rate limiting is NOT performed in this case.
     */
    public String processDataWithoutExternal(String customerId, String data) {
        System.out.println("\n=== Processing request WITHOUT external call ===");
        System.out.println("Customer: " + customerId + ", Data: " + data);
        
        // Business logic only - no rate limiting needed
        String result = "Local processing: " + data.toUpperCase();
        System.out.println("Result: " + result);
        return result;
    }
}
