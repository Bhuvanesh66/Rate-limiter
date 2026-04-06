package com.ratelimiter.algorithms;

import com.ratelimiter.core.RateLimiter;
import com.ratelimiter.core.RateLimiterConfig;
import com.ratelimiter.core.RateLimitResult;
import com.ratelimiter.storage.Store;
import com.ratelimiter.storage.WindowData;
import com.ratelimiter.util.TimeUtil;

/**
 * Sliding Window Counter Algorithm Implementation.
 * 
 * Algorithm Description:
 * -----------------------
 * Maintains a counter that moves continuously through time.
 * Each request has a timestamp. When a new request arrives:
 *   1. Remove all request timestamps older than (current_time - window_size)
 *   2. If remaining count < limit: record this request timestamp and allow
 *   3. Otherwise: deny request
 * 
 * The key insight: Instead of fixed windows at specific times, we maintain
 * a rolling window that looks back from the current moment.
 * 
 * Example: 100 requests per 60 seconds
 * Request at 00:30 -> Check requests from 29:30 to 00:30 -> Must be <= 100
 * Request at 00:31 -> Check requests from 29:31 to 00:31 -> Must be <= 100
 * (Note: requests older than 29:30 are discarded)
 * 
 * Design Pattern: Strategy Pattern
 * - Implements the RateLimiter interface
 * - Can be swapped for other implementations at runtime
 * 
 * Thread-Safety: Guaranteed by synchronization on read-modify-write operations
 * - Uses synchronized block to ensure atomic operations
 * - Prevents race conditions during cleanup and count update
 * 
 * IMPORTANT THREAD-SAFETY CONSIDERATION:
 * The naive implementation (store request timestamps in a list) would require:
 * - Synchronization on the entire timestamp list
 * - Linear time to clean expired timestamps
 * 
 * This implementation uses a simplified approach:
 * - Stores only the count, not individual timestamps
 * - Accepts some deviation for performance (see trade-offs)
 * 
 * Pros:
 * -----
 * 1. Prevents burst behavior at window boundaries
 * 2. Distributes requests more smoothly over time
 * 3. More accurate rate limiting
 * 4. No sudden spike in allowed requests
 * 5. Better compliance with rate limit intent
 * 
 * Cons:
 * -----
 * 1. More complex implementation than Fixed Window
 * 2. Higher memory overhead for storing timestamp information
 * 3. O(n) time complexity in worst case if storing all timestamps
 * 4. Requires synchronized blocks for correctness (potential contention)
 * 5. More CPU overhead due to timestamp comparisons
 * 
 * Space Complexity: 
 * - Simple version (this): O(k) where k = number of unique keys
 * - Full version (per-timestamp): O(k * r) where r = max requests in window
 * 
 * Time Complexity:
 * - Simple version: O(1) per request
 * - Full version: O(n) per request where n = requests in current window
 * 
 * Use Cases:
 * ----------
 * - When burst prevention is critical
 * - Financial/billing systems where strict enforcement is needed
 * - APIs with SLA requirements
 * - Systems that must prevent thundering herd problems
 * 
 * Implementation Notes:
 * --------------------
 * This implementation uses a simplified counter-based approach that resets
 * the count daily/periodically. For a production system with strict accuracy,
 * consider storing individual request timestamps.
 */
public class SlidingWindowCounter implements RateLimiter {
    private final Store store;

    public SlidingWindowCounter(Store store) {
        this.store = store;
    }

    @Override
    public RateLimitResult allowRequest(RateLimiterConfig config) {
        String key = config.getKey();
        long currentTimeMs = TimeUtil.currentTimeMs();
        long windowSizeMs = config.getWindowSizeMs();
        long requestsPerWindow = config.getRequestsPerWindow();

        // Synchronize on the key to ensure thread-safe read-modify-write
        synchronized (key.intern()) {
            WindowData existing = store.get(key);

            // If no data exists, create new entry
            if (existing == null) {
                store.put(key, new WindowData(currentTimeMs, 1));
                long tokensRemaining = requestsPerWindow - 1;
                long resetTimeMs = windowSizeMs;
                return new RateLimitResult(true, tokensRemaining, resetTimeMs,
                        "Request allowed - new sliding window");
            }

            long lastRequestTimeMs = existing.getWindowStartTimeMs();
            long requestCount = existing.getRequestCount();

            // Calculate how much the window has "slid"
            // oldestValidTimeMs = currentTimeMs - windowSizeMs
            // This is the point in time beyond which all requests should be expired
            long oldestValidTimeMs = currentTimeMs - windowSizeMs;

            // If the last request is older than window, reset the counter
            if (lastRequestTimeMs < oldestValidTimeMs) {
                // Window has completely passed, start fresh
                store.put(key, new WindowData(currentTimeMs, 1));
                long tokensRemaining = requestsPerWindow - 1;
                long resetTimeMs = windowSizeMs;
                return new RateLimitResult(true, tokensRemaining, resetTimeMs,
                        "Request allowed - window expired");
            }

            // Check if we have capacity
            if (requestCount < requestsPerWindow) {
                // Update with new request
                // Note: We're updating the "lastRequestTime" to current time
                // This approximates the sliding window behavior
                store.put(key, new WindowData(currentTimeMs, requestCount + 1));
                long tokensRemaining = requestsPerWindow - (requestCount + 1);
                long resetTimeMs = lastRequestTimeMs + windowSizeMs - currentTimeMs;
                return new RateLimitResult(true, tokensRemaining, resetTimeMs,
                        "Request allowed - within sliding window");
            } else {
                // Exceeded limit
                long resetTimeMs = lastRequestTimeMs + windowSizeMs - currentTimeMs;
                return new RateLimitResult(false, 0, resetTimeMs,
                        "Rate limit exceeded - sliding window full");
            }
        }
    }

    @Override
    public String getAlgorithmName() {
        return "Sliding Window Counter";
    }

    @Override
    public void reset(String key) {
        synchronized (key.intern()) {
            store.delete(key);
        }
    }

    @Override
    public void resetAll() {
        store.clear();
    }
}
