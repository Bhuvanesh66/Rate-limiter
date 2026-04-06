package com.ratelimiter.core;

/**
 * Result object returned by the rate limiter indicating whether a request is allowed.
 * 
 * Design Pattern: Result Object Pattern
 * - Encapsulates whether the request is allowed and metadata
 * - Immutable for thread-safety
 * - Contains additional information about the current quota status
 */
public class RateLimitResult {
    private final boolean allowed;
    private final long tokensRemaining;
    private final long resetTimeMs;
    private final String reason;

    /**
     * Constructor for rate limit result
     *
     * @param allowed - whether the request is allowed
     * @param tokensRemaining - number of tokens/requests remaining
     * @param resetTimeMs - time in milliseconds until the quota resets
     * @param reason - detailed reason if denied
     */
    public RateLimitResult(boolean allowed, long tokensRemaining, long resetTimeMs, String reason) {
        this.allowed = allowed;
        this.tokensRemaining = tokensRemaining;
        this.resetTimeMs = resetTimeMs;
        this.reason = reason;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public long getTokensRemaining() {
        return tokensRemaining;
    }

    public long getResetTimeMs() {
        return resetTimeMs;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return "RateLimitResult{" +
                "allowed=" + allowed +
                ", tokensRemaining=" + tokensRemaining +
                ", resetTimeMs=" + resetTimeMs +
                ", reason='" + reason + '\'' +
                '}';
    }
}
