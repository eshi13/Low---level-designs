package com.embedcache;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryCacheTest {

    @Test
    void putAndGet_basic() {
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(10)
                .evictionPolicy(EvictionPolicyType.LRU)
                .build();

        cache.put("u1", "alice");
        assertEquals("alice", cache.get("u1"));
        assertEquals(1, cache.size());
    }

    @Test
    void get_missing_isMiss() {
        Cache<String, String> cache = lru(10);
        assertNull(cache.get("missing"));
        CacheStats stats = cache.stats();
        assertEquals(0, stats.hits());
        assertEquals(1, stats.misses());
        assertEquals(0.0, stats.hitRate());
    }

    @Test
    void ttl_expiresOnGet() throws InterruptedException {
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(10)
                .evictionPolicy(EvictionPolicyType.LRU)
                .defaultTtl(Duration.ofMillis(50))
                .build();

        cache.put("k", "v");
        assertEquals("v", cache.get("k"));
        Thread.sleep(80);
        assertNull(cache.get("k"));
        assertEquals(0, cache.size());
    }

    @Test
    void perEntryTtl_overridesDefault() throws InterruptedException {
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(10)
                .evictionPolicy(EvictionPolicyType.LRU)
                .defaultTtl(Duration.ofMillis(50))
                .build();

        cache.put("short", "a");
        cache.put("forever", "b", Duration.ZERO);
        Thread.sleep(80);
        assertNull(cache.get("short"));
        assertEquals("b", cache.get("forever"));
    }

    @Test
    void lru_evictsLeastRecentlyUsed() {
        Cache<String, String> cache = lru(2);
        cache.put("a", "1");
        cache.put("b", "2");
        cache.get("a"); // a becomes most recent
        cache.put("c", "3"); // should evict b

        assertEquals("1", cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals("3", cache.get("c"));
        assertEquals(1, cache.stats().evictions());
    }

    @Test
    void lfu_evictsLeastFrequentlyUsed() {
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(2)
                .evictionPolicy(EvictionPolicyType.LFU)
                .build();

        cache.put("a", "1");
        cache.put("b", "2");
        cache.get("a");
        cache.get("a");
        cache.put("c", "3"); // should evict b (freq 1)

        assertEquals("1", cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals("3", cache.get("c"));
        assertEquals(1, cache.stats().evictions());
    }

    @Test
    void overwrite_updatesValueWithoutGrowingSize() {
        Cache<String, String> cache = lru(2);
        cache.put("a", "1");
        cache.put("a", "2");
        assertEquals("2", cache.get("a"));
        assertEquals(1, cache.size());
        assertEquals(0, cache.stats().evictions());
    }

    @Test
    void removeAndClear() {
        Cache<String, String> cache = lru(10);
        cache.put("a", "1");
        cache.put("b", "2");
        assertTrue(cache.remove("a"));
        assertFalse(cache.remove("a"));
        assertNull(cache.get("a"));
        cache.clear();
        assertEquals(0, cache.size());
        assertNull(cache.get("b"));
    }

    @Test
    void nullKeyOrValue_rejected() {
        Cache<String, String> cache = lru(10);
        assertThrows(NullPointerException.class, () -> cache.get(null));
        assertThrows(NullPointerException.class, () -> cache.put(null, "v"));
        assertThrows(NullPointerException.class, () -> cache.put("k", null));
    }

    @Test
    void builder_requiresSizeAndPolicy() {
        assertThrows(IllegalStateException.class,
                () -> CacheBuilder.<String, String>newBuilder().build());
        assertThrows(IllegalStateException.class,
                () -> CacheBuilder.<String, String>newBuilder().maximumSize(1).build());
        assertThrows(IllegalArgumentException.class,
                () -> CacheBuilder.<String, String>newBuilder().maximumSize(0));
    }

    @Test
    void stats_hitRate() {
        Cache<String, String> cache = lru(10);
        cache.put("a", "1");
        cache.get("a");
        cache.get("missing");
        CacheStats stats = cache.stats();
        assertEquals(1, stats.hits());
        assertEquals(1, stats.misses());
        assertEquals(0.5, stats.hitRate());
        assertEquals(1, stats.size());
    }

    private static Cache<String, String> lru(int max) {
        return CacheBuilder.<String, String>newBuilder()
                .maximumSize(max)
                .evictionPolicy(EvictionPolicyType.LRU)
                .build();
    }
}
