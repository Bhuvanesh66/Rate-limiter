package com.ratelimiter.core;

/**
 * Main abstraction for Rate Limiting System.
 * 
 * Design Pattern: Strategy Pattern + Template Method Pattern
 * - Defines the contract for all rate limiting algorithms
 * - Each algorithm (Fixed Window, Sliding Window, Token Bucket, etc.) implements this interface
 * - Allows switching between algorithms at runtime without changing client code
 * 
 * Design Principle: Open/Closed Principle (SOLID)
 * - Open for extension: New algorithms can be added without modifying existing code
 * - Closed for modification: The interface remains stable
 * 
 * Thread-Safety: Implementations must be thread-safe
 * - Each implementation is responsible for ensuring thread-safety
 * - Can use synchronized blocks, locks, or atomic operations
 */
public interface RateLimiter {

    /**
     * Check if a request is allowed based on the rate limiting algorithm.
     * This method should be called before making an external API call.
     * 
     * @param config - rate limiting configuration containing the key and limits
     * @return RateLimitResult object indicating if the request is allowed
     */
    RateLimitResult allowRequest(RateLimiterConfig config);

    /**
     * Get the name/type of the rate limiting algorithm.
     * Useful for logging and debugging.
     * 
     * @return algorithm name
     */
    String getAlgorithmName();

    /**
     * Reset the rate limiter state for a specific key.
     * Useful for testing and cleanup.
     * 
     * @param key - the rate limiting key to reset
     */
    void reset(String key);

    /**
     * Reset all rate limit data, clearing all keys.
     * Useful for system-wide resets.
     */
    void resetAll();
}
