package com.embedcache;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrentCacheTest {

    @Test
    void manyThreads_putGetRemove_noCorruptionAndSizeBounded() throws Exception {
        int maxSize = 100;
        Cache<Integer, Integer> cache = CacheBuilder.<Integer, Integer>newBuilder()
                .maximumSize(maxSize)
                .evictionPolicy(EvictionPolicyType.LRU)
                .build();

        int threads = 8;
        int opsPerThread = 5_000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            futures.add(pool.submit(() -> {
                try {
                    start.await();
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    for (int i = 0; i < opsPerThread; i++) {
                        int key = rnd.nextInt(200);
                        switch (rnd.nextInt(3)) {
                            case 0 -> cache.put(key, key);
                            case 1 -> cache.get(key);
                            default -> cache.remove(key);
                        }
                    }
                } catch (Throwable e) {
                    failure.compareAndSet(null, e);
                }
            }));
        }

        start.countDown();
        for (Future<?> f : futures) {
            f.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));

        assertNull(failure.get(), () -> "worker failed: " + failure.get());
        assertTrue(cache.size() <= maxSize, "size exceeded maximumSize");

        CacheStats stats = cache.stats();
        assertTrue(stats.hits() >= 0);
        assertTrue(stats.misses() >= 0);
        assertTrue(stats.evictions() >= 0);
        assertTrue(stats.size() <= maxSize);
        assertTrue(stats.hits() + stats.misses() > 0);
    }

    @Test
    void concurrentLfu_sizeStaysWithinCapacity() throws Exception {
        int maxSize = 50;
        Cache<Integer, String> cache = CacheBuilder.<Integer, String>newBuilder()
                .maximumSize(maxSize)
                .evictionPolicy(EvictionPolicyType.LFU)
                .build();

        int threads = 6;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            futures.add(pool.submit(() -> {
                start.await();
                ThreadLocalRandom rnd = ThreadLocalRandom.current();
                for (int i = 0; i < 3_000; i++) {
                    int key = rnd.nextInt(100);
                    cache.put(key, "v" + key);
                    cache.get(key);
                }
                return null;
            }));
        }

        start.countDown();
        for (Future<?> f : futures) {
            f.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
        assertTrue(cache.size() <= maxSize);
    }
}
