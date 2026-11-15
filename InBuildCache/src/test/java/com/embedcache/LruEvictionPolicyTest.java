package com.embedcache;

import com.embedcache.eviction.LruEvictionPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LruEvictionPolicyTest {

    private LruEvictionPolicy<String> policy;

    @BeforeEach
    void setUp() {
        policy = new LruEvictionPolicy<>();
    }

    @Test
    void insertOrder_evictsLeastRecentlyInserted() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordInsert("c");

        assertEquals("a", policy.evictKey());
        assertEquals(2, policy.size());
    }

    @Test
    void access_movesKeyToMostRecent() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordInsert("c");

        policy.recordAccess("a");

        assertEquals("b", policy.evictKey());
        assertEquals("c", policy.evictKey());
        assertEquals("a", policy.evictKey());
    }

    @Test
    void recordRemoval_dropsKeyFromOrder() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.recordInsert("c");

        policy.recordRemoval("b");

        assertEquals("a", policy.evictKey());
        assertEquals("c", policy.evictKey());
        assertEquals(0, policy.size());
    }

    @Test
    void clear_resetsState() {
        policy.recordInsert("a");
        policy.recordInsert("b");
        policy.clear();

        assertEquals(0, policy.size());
        assertThrows(Exception.class, policy::evictKey);
    }

    @Test
    void recordAccess_unknownKey_throws() {
        assertThrows(IllegalStateException.class, () -> policy.recordAccess("missing"));
    }
}
