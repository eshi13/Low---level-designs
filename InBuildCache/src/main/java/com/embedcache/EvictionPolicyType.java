package com.embedcache;

import com.embedcache.eviction.EvictionPolicy;
import com.embedcache.eviction.LfuEvictionPolicy;
import com.embedcache.eviction.LruEvictionPolicy;

/**
 * Selects which eviction strategy the builder constructs at create time.
 */
public enum EvictionPolicyType {
    LRU,
    LFU;

    <K> EvictionPolicy<K> createPolicy() {
        return switch (this) {
            case LRU -> new LruEvictionPolicy<>();
            case LFU -> new LfuEvictionPolicy<>();
        };
    }
}
