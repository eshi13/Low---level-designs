package com.embedcache;

import com.embedcache.eviction.LfuEvictionPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LfuEvictionPolicyTest {

    private LfuEvictionPolicy<String> policy;

    @BeforeEach
    void setUp() {
        policy = new LfuEvictionPolicy<>();
    }

    @Test
    void insertOnly_evictsOldestAtFreqOne() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordInsert("c");

        assertEquals("a", policy.evictKey());
        assertEquals("b", policy.evictKey());
        assertEquals("c", policy.evictKey());
    }

    @Test
    void access_bumpsFrequency_soLeastFrequentEvicted() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordInsert("c");

        policy.recordAccess("a");
        policy.recordAccess("a");
        policy.recordAccess("b");

        // a freq=3, b freq=2, c freq=1 → evict c
        assertEquals("c", policy.evictKey());
        // now b is least frequent
        assertEquals("b", policy.evictKey());
        assertEquals("a", policy.evictKey());
    }

    @Test
    void sameFrequency_evictsOldestInBucket() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordAccess("a");
        policy.recordAccess("b");
        // both at freq 2; a accessed first so a is older in that bucket? 
        // Actually both started at 1; a bumped first then b.
        // At freq 2: a added first (older at tail), b newer at head → evict a
        policy.recordInsert("c"); // c at freq 1

        assertEquals("c", policy.evictKey());
        assertEquals("a", policy.evictKey());
        assertEquals("b", policy.evictKey());
    }

    @Test
    void recordRemoval_dropsKey() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordAccess("a");
        policy.recordRemoval("b");

        assertEquals(1, policy.size());
        assertEquals("a", policy.evictKey());
    }

    @Test
    void clear_resetsState() {
        policy.recordInsert("a");
        policy.recordAccess("a");
        policy.clear();

        assertEquals(0, policy.size());
        assertThrows(Exception.class, policy::evictKey);
    }

    @Test
    void recordAccess_unknownKey_throws() {
        assertThrows(IllegalStateException.class, () -> policy.recordAccess("missing"));
    }
}
