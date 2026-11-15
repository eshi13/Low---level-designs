package com.embedcache;

import com.embedcache.eviction.EvictionPolicy;

import java.time.Duration;
import java.util.Objects;

/**
 * Fluent configuration for an {@link InMemoryCache}.
 * <p>
 * Capacity and eviction policy are required; default TTL is optional (none).
 *
 * @param <K> key type
 * @param <V> value type
 */
public final class CacheBuilder<K, V> {

    private Integer maximumSize;
    private EvictionPolicyType evictionPolicyType;
    private Duration defaultTtl;

    private CacheBuilder() {
    }

    public static <K, V> CacheBuilder<K, V> newBuilder() {
        return new CacheBuilder<>();
    }

    public CacheBuilder<K, V> maximumSize(int maximumSize) {
        if (maximumSize <= 0) {
            throw new IllegalArgumentException("maximumSize must be > 0");
        }
        this.maximumSize = maximumSize;
        return this;
    }

    public CacheBuilder<K, V> evictionPolicy(EvictionPolicyType evictionPolicyType) {
        this.evictionPolicyType = Objects.requireNonNull(evictionPolicyType, "evictionPolicyType");
        return this;
    }

    /**
     * Default TTL applied by {@link Cache#put(Object, Object)}.
     * {@code null}, zero, or negative means never expires.
     */
    public CacheBuilder<K, V> defaultTtl(Duration defaultTtl) {
        this.defaultTtl = defaultTtl;
        return this;
    }

    public Cache<K, V> build() {
        if (maximumSize == null) {
            throw new IllegalStateException("maximumSize is required");
        }
        if (evictionPolicyType == null) {
            throw new IllegalStateException("evictionPolicy is required");
        }
        EvictionPolicy<K> policy = evictionPolicyType.createPolicy();
        return new InMemoryCache<>(maximumSize, policy, defaultTtl);
    }
}
