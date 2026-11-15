package com.embedcache;

import com.embedcache.eviction.EvictionPolicy;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe in-memory {@link Cache} with pluggable eviction and lazy TTL.
 * <p>
 * Concurrency model (chosen for correctness + learnability): all mutating paths
 * and get (access-order / lazy expire) take a single {@link ReentrantLock} so the
 * eviction policy and the map stay consistent. Libraries like Caffeine use finer
 * techniques for extreme throughput; a single lock is the right first
 * production-safe teaching design.
 * <p>
 * TTL uses lazy expiry on get/put/size — no background cleaner in v1.
 *
 * @param <K> key type
 * @param <V> value type
 */
final class InMemoryCache<K, V> implements Cache<K, V> {

    private final ConcurrentHashMap<K, CacheEntry<V>> store = new ConcurrentHashMap<>();
    private final EvictionPolicy<K> policy;
    private final ReentrantLock lock = new ReentrantLock();
    private final AtomicLong hits = new AtomicLong();
    private final AtomicLong misses = new AtomicLong();
    private final AtomicLong evictions = new AtomicLong();
    private final int maximumSize;
    private final Duration defaultTtl;

    InMemoryCache(int maximumSize, EvictionPolicy<K> policy, Duration defaultTtl) {
        this.maximumSize = maximumSize;
        this.policy = Objects.requireNonNull(policy, "policy");
        this.defaultTtl = defaultTtl;
    }

    @Override
    public V get(K key) {
        Objects.requireNonNull(key, "key");
        lock.lock();
        try {
            CacheEntry<V> entry = store.get(key);
            if (entry == null) {
                misses.incrementAndGet();
                return null;
            }
            if (entry.isExpired()) {
                removeEntry(key);
                misses.incrementAndGet();
                return null;
            }
            policy.recordAccess(key);
            hits.incrementAndGet();
            return entry.getValue();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void put(K key, V value) {
        put(key, value, defaultTtl);
    }

    @Override
    public void put(K key, V value, Duration ttl) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        long expireAt = toExpireAtMillis(ttl);

        lock.lock();
        try {
            CacheEntry<V> existing = store.get(key);
            if (existing != null) {
                if (existing.isExpired()) {
                    removeEntry(key);
                } else {
                    existing.setValue(value);
                    existing.setExpireAtMillis(expireAt);
                    policy.recordAccess(key);
                    return;
                }
            }

            while (policy.size() >= maximumSize) {
                K victim = policy.evictKey();
                store.remove(victim);
                evictions.incrementAndGet();
            }

            store.put(key, new CacheEntry<>(value, expireAt));
            policy.recordInsert(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean remove(K key) {
        Objects.requireNonNull(key, "key");
        lock.lock();
        try {
            CacheEntry<V> removed = store.remove(key);
            if (removed == null) {
                return false;
            }
            policy.recordRemoval(key);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void clear() {
        lock.lock();
        try {
            store.clear();
            policy.clear();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int size() {
        lock.lock();
        try {
            return liveSize();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public CacheStats stats() {
        lock.lock();
        try {
            return new CacheStats(hits.get(), misses.get(), evictions.get(), liveSize());
        } finally {
            lock.unlock();
        }
    }

    private int liveSize() {
        int count = 0;
        for (Map.Entry<K, CacheEntry<V>> e : store.entrySet()) {
            if (!e.getValue().isExpired()) {
                count++;
            }
        }
        return count;
    }

    private void removeEntry(K key) {
        store.remove(key);
        policy.recordRemoval(key);
    }

    private static long toExpireAtMillis(Duration ttl) {
        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            return -1L;
        }
        return System.currentTimeMillis() + ttl.toMillis();
    }
}
