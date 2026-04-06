package com.ratelimiter.exceptions;

/**
 * Exception thrown when a rate limit is exceeded.
 * 
 * Design Pattern: Custom Exception Pattern
 * - Provides detailed information about the rate limit violation
 * - Can be caught and handled specifically by client code
 * - Contains metadata about the rate limit state
 */
public class RateLimitExceededException extends RuntimeException {
    private final String key;
    private final long resetTimeMs;
    private final long tokensRemaining;

    public RateLimitExceededException(String message, String key, long resetTimeMs, long tokensRemaining) {
        super(message);
        this.key = key;
        this.resetTimeMs = resetTimeMs;
        this.tokensRemaining = tokensRemaining;
    }

    public String getKey() {
        return key;
    }

    public long getResetTimeMs() {
        return resetTimeMs;
    }

    public long getTokensRemaining() {
        return tokensRemaining;
    }
}
