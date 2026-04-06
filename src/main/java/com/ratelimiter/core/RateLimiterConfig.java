package com.ratelimiter.core;

/**
 * Configuration for rate limiting rules.
 * 
 * Design Pattern: Configuration Object Pattern
 * - Encapsulates all configuration parameters
 * - Immutable and thread-safe
 * - Builder pattern for flexible construction
 * - Supports multiple limit configurations (per minute, per hour, etc.)
 */
public class RateLimiterConfig {
    private final long requestsPerWindow;
    private final long windowSizeMs;
    private final String key;

    /**
     * Constructor for RateLimiterConfig
     *
     * @param requestsPerWindow - maximum requests allowed in the window
     * @param windowSizeMs - size of the time window in milliseconds
     * @param key - identifier for the rate limit key (customer, tenant, API key, etc.)
     */
    public RateLimiterConfig(long requestsPerWindow, long windowSizeMs, String key) {
        if (requestsPerWindow <= 0) {
            throw new IllegalArgumentException("requestsPerWindow must be positive");
        }
        if (windowSizeMs <= 0) {
            throw new IllegalArgumentException("windowSizeMs must be positive");
        }
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("key cannot be null or empty");
        }
        this.requestsPerWindow = requestsPerWindow;
        this.windowSizeMs = windowSizeMs;
        this.key = key;
    }

    public long getRequestsPerWindow() {
        return requestsPerWindow;
    }

    public long getWindowSizeMs() {
        return windowSizeMs;
    }

    public String getKey() {
        return key;
    }

    /**
     * Builder class for fluent configuration creation.
     * Makes it easy to create different configurations.
     */
    public static class Builder {
        private long requestsPerWindow;
        private long windowSizeMs;
        private String key;

        public Builder requestsPerWindow(long requestsPerWindow) {
            this.requestsPerWindow = requestsPerWindow;
            return this;
        }

        public Builder windowSizeMs(long windowSizeMs) {
            this.windowSizeMs = windowSizeMs;
            return this;
        }

        public Builder key(String key) {
            this.key = key;
            return this;
        }

        /**
         * Convenience builder method for common configurations.
         * Example: 100 requests per minute
         */
        public Builder perMinute(long requests) {
            this.requestsPerWindow = requests;
            this.windowSizeMs = 60 * 1000; // 1 minute in ms
            return this;
        }

        /**
         * Convenience builder method for common configurations.
         * Example: 1000 requests per hour
         */
        public Builder perHour(long requests) {
            this.requestsPerWindow = requests;
            this.windowSizeMs = 60 * 60 * 1000; // 1 hour in ms
            return this;
        }

        /**
         * Convenience builder method for common configurations.
         * Example: 10 requests per second
         */
        public Builder perSecond(long requests) {
            this.requestsPerWindow = requests;
            this.windowSizeMs = 1000; // 1 second in ms
            return this;
        }

        public RateLimiterConfig build() {
            return new RateLimiterConfig(requestsPerWindow, windowSizeMs, key);
        }
    }

    @Override
    public String toString() {
        return "RateLimiterConfig{" +
                "requestsPerWindow=" + requestsPerWindow +
                ", windowSizeMs=" + windowSizeMs +
                ", key='" + key + '\'' +
                '}';
    }
}
