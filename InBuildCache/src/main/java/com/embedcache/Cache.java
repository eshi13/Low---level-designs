package com.embedcache;

import java.time.Duration;

/**
 * Public contract for an embeddable in-memory cache.
 * <p>
 * Services should depend on this interface, not on a concrete implementation,
 * so the backing store can change without touching callers.
 * <p>
 * Null keys and null values are rejected with {@link NullPointerException}.
 *
 * @param <K> key type
 * @param <V> value type
 */
public interface Cache<K, V> {


    V get(K key);
    void put(K key, V value);
    void put(K key, V value, Duration ttl);
    boolean remove(K key);
    void clear();

    /**
     * Number of live (non-expired) entries.
     */
    int size();

    /**
     * Immutable snapshot of hit/miss/eviction counters and current size.
     */
    CacheStats stats();
}
