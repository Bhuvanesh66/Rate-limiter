package com.ratelimiter.storage;

import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of the Store interface.
 * 
 * Design Pattern: Singleton Pattern + Thread-Safe Implementation
 * - Uses ConcurrentHashMap for thread-safe access without explicit locking
 * - Suitable for single-machine deployments
 * - Automatic cleanup through garbage collection
 * 
 * Thread-Safety: Guaranteed by ConcurrentHashMap
 * - All operations are atomic at the map level
 * - Thread-safe without external synchronization
 * 
 * Trade-offs:
 * Pros:
 * - Very fast O(1) average case operations
 * - No external dependencies (Redis, database)
 * - Simple to use and test
 * Cons:
 * - All data lost on application restart
 * - Not suitable for distributed systems
 * - Memory usage grows unbounded (no eviction policy)
 */
public class InMemoryStore implements Store {
    private final ConcurrentHashMap<String, WindowData> data = new ConcurrentHashMap<>();

    @Override
    public WindowData get(String key) {
        return data.get(key);
    }

    @Override
    public void put(String key, WindowData windowData) {
        data.put(key, windowData);
    }

    @Override
    public void delete(String key) {
        data.remove(key);
    }

    @Override
    public void clear() {
        data.clear();
    }

    @Override
    public boolean exists(String key) {
        return data.containsKey(key);
    }

    @Override
    public long size() {
        return data.size();
    }
}
