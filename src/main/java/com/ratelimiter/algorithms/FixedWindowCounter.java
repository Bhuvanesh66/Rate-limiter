package com.ratelimiter.algorithms;

import com.ratelimiter.core.RateLimiter;
import com.ratelimiter.core.RateLimiterConfig;
import com.ratelimiter.core.RateLimitResult;
import com.ratelimiter.storage.Store;
import com.ratelimiter.storage.WindowData;
import com.ratelimiter.util.TimeUtil;

/**
 * Fixed Window Counter Algorithm Implementation.
 * 
 * Algorithm Description:
 * -----------------------
 * The time is divided into fixed-size windows (seconds, minutes, hours, etc.).
 * Each window has a counter that starts at 0.
 * When a request arrives:
 *   1. Determine which window the request falls into
 *   2. If counter < limit: increment counter and allow request
 *   3. If counter >= limit: deny request
 * When the window expires, the counter resets to 0.
 * 
 * Example: 100 requests per minute
 * - Window 1: 00:00-00:59 (100 requests allowed)
 * - Window 2: 01:00-01:59 (100 requests allowed)
 * - etc.
 * 
 * Design Pattern: Strategy Pattern
 * - Implements the RateLimiter interface
 * - Can be swapped for other implementations at runtime
 * - Encapsulates the Fixed Window algorithm logic
 * 
 * Thread-Safety: Guaranteed by Store implementation (using ConcurrentHashMap)
 * - All operations are delegated to the Store which handles synchronization
 * - The algorithm logic itself is stateless, so multiple threads can call it safely
 * 
 * Pros:
 * -----
 * 1. Very simple and easy to understand
 * 2. Memory efficient - only stores one counter per key
 * 3. Low computational overhead - O(1) time complexity
 * 4. Suitable for distributed systems with atomic operations
 * 
 * Cons:
 * -----
 * 1. Allows burst at window boundaries
 *    Example: If limit is 100/minute and current counter is at 99:
 *    - User can make 1 request in current window
 *    - At the boundary, 100 requests can be made in next window
 *    - In 2 seconds (near boundary), user gets 199 requests instead of 100
 *    
 * 2. Not smooth distribution of requests over time
 * 3. Race condition at window boundaries (less critical with fixed windows)
 * 
 * Space Complexity: O(k) where k = number of unique keys
 * Time Complexity: O(1) per request
 * 
 * Use Cases:
 * ----------
 * - Simple rate limiting scenarios
 * - When burst behavior is acceptable
 * - High throughput systems where simplicity is preferred
 * - Cost-conscious systems due to low overhead
 */
public class FixedWindowCounter implements RateLimiter {
    private final Store store;

    public FixedWindowCounter(Store store) {
        this.store = store;
    }

    @Override
    public RateLimitResult allowRequest(RateLimiterConfig config) {
        String key = config.getKey();
        long currentTimeMs = TimeUtil.currentTimeMs();
        long windowSizeMs = config.getWindowSizeMs();
        long requestsPerWindow = config.getRequestsPerWindow();

        // Calculate the window start time (which fixed window does this request belong to)
        // If windowSize = 60000ms and currentTime = 83000ms:
        // windowStart = (83000 / 60000) * 60000 = 1 * 60000 = 60000
        long windowStartMs = (currentTimeMs / windowSizeMs) * windowSizeMs;

        // Thread-safe read-modify-write operation through Store
        WindowData existing = store.get(key);

        // If no data exists for this key, create new window
        if (existing == null) {
            store.put(key, new WindowData(windowStartMs, 1));
            long tokensRemaining = requestsPerWindow - 1;
            return new RateLimitResult(true, tokensRemaining, windowStartMs + windowSizeMs, "Request allowed");
        }

        long existingWindowStartMs = existing.getWindowStartTimeMs();
        long existingCount = existing.getRequestCount();

        // Check if we're still in the same window
        if (existingWindowStartMs == windowStartMs) {
            // Same window
            if (existingCount < requestsPerWindow) {
                // Still have capacity in this window
                store.put(key, new WindowData(windowStartMs, existingCount + 1));
                long tokensRemaining = requestsPerWindow - (existingCount + 1);
                return new RateLimitResult(true, tokensRemaining, windowStartMs + windowSizeMs, "Request allowed");
            } else {
                // Exceeded limit in this window
                long resetTimeMs = windowStartMs + windowSizeMs - currentTimeMs;
                return new RateLimitResult(false, 0, resetTimeMs, "Rate limit exceeded for window");
            }
        } else {
            // Different window - reset counter
            store.put(key, new WindowData(windowStartMs, 1));
            long tokensRemaining = requestsPerWindow - 1;
            return new RateLimitResult(true, tokensRemaining, windowStartMs + windowSizeMs, "New window, request allowed");
        }
    }

    @Override
    public String getAlgorithmName() {
        return "Fixed Window Counter";
    }

    @Override
    public void reset(String key) {
        store.delete(key);
    }

    @Override
    public void resetAll() {
        store.clear();
    }
}
