package com.ratelimiter.storage;

/**
 * Data structure to store the state of a request window.
 * Used by algorithms to track request counts and timestamps.
 * 
 * Design Pattern: Data Transfer Object (DTO)
 * - Simple container for window data
 * - Immutable to ensure thread-safety
 */
public class WindowData {
    private final long windowStartTimeMs;
    private final long requestCount;

    public WindowData(long windowStartTimeMs, long requestCount) {
        this.windowStartTimeMs = windowStartTimeMs;
        this.requestCount = requestCount;
    }

    public long getWindowStartTimeMs() {
        return windowStartTimeMs;
    }

    public long getRequestCount() {
        return requestCount;
    }

    @Override
    public String toString() {
        return "WindowData{" +
                "windowStartTimeMs=" + windowStartTimeMs +
                ", requestCount=" + requestCount +
                '}';
    }
}
