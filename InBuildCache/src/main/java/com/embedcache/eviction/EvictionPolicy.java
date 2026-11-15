package com.embedcache.eviction;

/**
 * Strategy for deciding which key to drop when the cache is at capacity.
 * <p>
 * The cache never branches on LRU vs LFU; it only calls these methods.
 * Implementations must be used under the cache's lock (they are not thread-safe alone).
 *
 * @param <K> key type
 */
public interface EvictionPolicy<K> {

    /** Called on a successful get (or overwrite refresh). */
    void recordAccess(K key);

    /** Called when a new key is inserted. */
    void recordInsert(K key);

    /** Called when a key is removed, overwritten out, or expired. */
    void recordRemoval(K key);

    /**
     * Returns and removes the key that should be evicted.
     * Caller must also remove it from the store.
     */
    K evictKey();

    /** Number of keys currently tracked by this policy. */
    int size();

    /** Clears all tracking state. */
    void clear();
}
