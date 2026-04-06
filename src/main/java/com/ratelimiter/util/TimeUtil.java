package com.ratelimiter.util;

/**
 * Utility class for time operations.
 * 
 * Design Pattern: Utility Class Pattern
 * - Centralized time operations for consistency
 * - Easier to mock and test
 * - Can be extended for timezone support, etc.
 * 
 * Single Responsibility Principle: Only handles time-related operations
 */
public class TimeUtil {

    /**
     * Get current system time in milliseconds.
     * Extracted into a method to facilitate testing and mocking.
     *
     * @return current time in milliseconds
     */
    public static long currentTimeMs() {
        return System.currentTimeMillis();
    }

    /**
     * Convert seconds to milliseconds.
     *
     * @param seconds - time in seconds
     * @return time in milliseconds
     */
    public static long secondsToMs(long seconds) {
        return seconds * 1000;
    }

    /**
     * Convert minutes to milliseconds.
     *
     * @param minutes - time in minutes
     * @return time in milliseconds
     */
    public static long minutesToMs(long minutes) {
        return minutes * 60 * 1000;
    }

    /**
     * Convert hours to milliseconds.
     *
     * @param hours - time in hours
     * @return time in milliseconds
     */
    public static long hoursToMs(long hours) {
        return hours * 60 * 60 * 1000;
    }
}
