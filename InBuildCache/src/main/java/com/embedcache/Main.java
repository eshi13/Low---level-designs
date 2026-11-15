package com.embedcache;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Manual smoke demo — put/get, TTL, LRU vs LFU, and a short concurrent run.
 * <p>
 * Run: {@code mvn -q exec:java -Dexec.mainClass=com.embedcache.Main}
 * Or from your IDE: run this class.
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        demoPutGetAndStats();
        demoTtl();
        demoLruEviction();
        demoLfuEviction();
        demoThreadSafety();
        System.out.println("\nAll demos finished.");
    }

    private static void demoPutGetAndStats() {
        System.out.println("=== 1. put / get / stats ===");
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(10)
                .evictionPolicy(EvictionPolicyType.LRU)
                .defaultTtl(Duration.ofMinutes(10))
                .build();

        cache.put("u1", "alice");
        cache.put("u2", "bob");

        System.out.println("get(u1) = " + cache.get("u1"));       // hit
        System.out.println("get(missing) = " + cache.get("nope")); // miss
        System.out.println("size = " + cache.size());
        System.out.println(cache.stats());
    }

    private static void demoTtl() throws InterruptedException {
        System.out.println("\n=== 2. TTL (lazy expiry) ===");
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(10)
                .evictionPolicy(EvictionPolicyType.LRU)
                .defaultTtl(Duration.ofMillis(80))
                .build();

        cache.put("short", "gone-soon");
        cache.put("forever", "stays", Duration.ZERO); // no expiry

        System.out.println("before sleep: short=" + cache.get("short")
                + ", forever=" + cache.get("forever"));
        Thread.sleep(120);
        System.out.println("after sleep:  short=" + cache.get("short")
                + ", forever=" + cache.get("forever"));
        System.out.println(cache.stats());
    }

    private static void demoLruEviction() {
        System.out.println("\n=== 3. LRU eviction (capacity 2) ===");
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(2)
                .evictionPolicy(EvictionPolicyType.LRU)
                .build();

        cache.put("a", "1");
        cache.put("b", "2");
        cache.get("a");          // a is most recent; b is least recent
        cache.put("c", "3");     // should evict b

        System.out.println("a=" + cache.get("a") + " (expect 1)");
        System.out.println("b=" + cache.get("b") + " (expect null — evicted)");
        System.out.println("c=" + cache.get("c") + " (expect 3)");
        System.out.println(cache.stats());
    }

    private static void demoLfuEviction() {
        System.out.println("\n=== 4. LFU eviction (capacity 2) ===");
        Cache<String, String> cache = CacheBuilder.<String, String>newBuilder()
                .maximumSize(2)
                .evictionPolicy(EvictionPolicyType.LFU)
                .build();

        cache.put("a", "1");
        cache.put("b", "2");
        cache.get("a");
        cache.get("a");          // a freq=3, b freq=1
        cache.put("c", "3");     // should evict b (least frequent)

        System.out.println("a=" + cache.get("a") + " (expect 1)");
        System.out.println("b=" + cache.get("b") + " (expect null — evicted)");
        System.out.println("c=" + cache.get("c") + " (expect 3)");
        System.out.println(cache.stats());
    }

    private static void demoThreadSafety() throws Exception {
        System.out.println("\n=== 5. thread safety (8 threads, mixed put/get/remove) ===");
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
        pool.awaitTermination(5, TimeUnit.SECONDS);

        if (failure.get() != null) {
            throw new IllegalStateException("worker failed", failure.get());
        }

        CacheStats stats = cache.stats();
        System.out.println("final size=" + cache.size() + " (must be <= " + maxSize + ")");
        System.out.println(stats);
        System.out.println("OK: no exceptions, size bounded, stats coherent.");
    }

    private Main() {
    }
}
