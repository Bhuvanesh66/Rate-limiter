package com.ratelimiter.storage;

/**
 * Abstract interface for storing rate limit data.
 * 
 * Design Pattern: Strategy Pattern + Repository Pattern
 * - Abstracts the storage mechanism from the rate limiting algorithm
 * - Allows plugging in different storage backends (in-memory, Redis, database, etc.)
 * - Each algorithm doesn't need to know HOW data is stored, only that it is
 * 
 * Design Principle: Dependency Inversion (SOLID)
 * - Algorithms depend on abstraction (Store) not concrete implementations
 * - Easy to swap storage backends without changing algorithms
 */
public interface Store {

    /**
     * Get the window data for a specific key.
     * Returns null if key doesn't exist.
     *
     * @param key - identifier for the rate limit bucket
     * @return WindowData or null if not found
     */
    WindowData get(String key);

    /**
     * Store or update window data for a specific key.
     *
     * @param key - identifier for the rate limit bucket
     * @param windowData - the window data to store
     */
    void put(String key, WindowData windowData);

    /**
     * Remove data for a specific key.
     * Useful for cleanup.
     *
     * @param key - identifier for the rate limit bucket
     */
    void delete(String key);

    /**
     * Remove all stored data.
     * Useful for system-wide resets.
     */
    void clear();

    /**
     * Check if a key exists in the store.
     *
     * @param key - identifier to check
     * @return true if key exists, false otherwise
     */
    boolean exists(String key);

    /**
     * Get the current size (number of keys) in the store.
     * Useful for monitoring.
     *
     * @return number of keys stored
     */
    long size();
}
