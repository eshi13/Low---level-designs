package com.embedcache.eviction;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Least-frequently-used eviction with O(1) operations via frequency buckets.
 * <p>
 * Each frequency has a doubly linked list of keys (oldest at the tail of that bucket).
 * On ties (same frequency), the oldest key in the min-frequency bucket is evicted.
 * Not thread-safe on its own; the cache holds a lock around all policy calls.
 *
 * @param <K> key type
 */
public final class LfuEvictionPolicy<K> implements EvictionPolicy<K> {

    private final Map<K, Node<K>> keyToNode = new HashMap<>();
    private final Map<Integer, FreqList<K>> freqToList = new HashMap<>();
    private int minFreq = 0;

    @Override
    public void recordAccess(K key) {
        Node<K> node = keyToNode.get(key);
        if (node == null) {
            throw new IllegalStateException("Access recorded for unknown key: " + key);
        }
        int oldFreq = node.freq;
        FreqList<K> oldList = freqToList.get(oldFreq);
        oldList.remove(node);
        if (oldList.isEmpty()) {
            freqToList.remove(oldFreq);
            if (minFreq == oldFreq) {
                minFreq = oldFreq + 1;
            }
        }
        node.freq = oldFreq + 1;
        freqToList.computeIfAbsent(node.freq, f -> new FreqList<>()).addToHead(node);
    }

    @Override
    public void recordInsert(K key) {
        if (keyToNode.containsKey(key)) {
            throw new IllegalStateException("Insert recorded for existing key: " + key);
        }
        Node<K> node = new Node<>(key, 1);
        keyToNode.put(key, node);
        freqToList.computeIfAbsent(1, f -> new FreqList<>()).addToHead(node);
        minFreq = 1;
    }

    @Override
    public void recordRemoval(K key) {
        Node<K> node = keyToNode.remove(key);
        if (node == null) {
            return;
        }
        FreqList<K> list = freqToList.get(node.freq);
        list.remove(node);
        if (list.isEmpty()) {
            freqToList.remove(node.freq);
            // minFreq is refreshed lazily on next insert/evict if needed
        }
    }

    @Override
    public K evictKey() {
        if (keyToNode.isEmpty()) {
            throw new NoSuchElementException("Nothing to evict");
        }
        while (minFreq > 0) {
            FreqList<K> list = freqToList.get(minFreq);
            if (list != null && !list.isEmpty()) {
                Node<K> victim = list.removeTail();
                keyToNode.remove(victim.key);
                if (list.isEmpty()) {
                    freqToList.remove(minFreq);
                }
                return victim.key;
            }
            minFreq++;
        }
        throw new NoSuchElementException("Nothing to evict");
    }

    @Override
    public int size() {
        return keyToNode.size();
    }

    @Override
    public void clear() {
        keyToNode.clear();
        freqToList.clear();
        minFreq = 0;
    }

    private static final class Node<K> {
        final K key;
        int freq;
        Node<K> prev;
        Node<K> next;

        Node(K key, int freq) {
            this.key = key;
            this.freq = freq;
        }
    }

    /**
     * Doubly linked list for one frequency bucket.
     * Head = newest; tail = oldest (eviction candidate on ties).
     */
    private static final class FreqList<K> {
        private final Node<K> head = new Node<>(null, 0);
        private final Node<K> tail = new Node<>(null, 0);
        private int size;

        FreqList() {
            head.next = tail;
            tail.prev = head;
        }

        void addToHead(Node<K> node) {
            node.prev = head;
            node.next = head.next;
            head.next.prev = node;
            head.next = node;
            size++;
        }

        void remove(Node<K> node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            node.prev = null;
            node.next = null;
            size--;
        }

        Node<K> removeTail() {
            Node<K> node = tail.prev;
            remove(node);
            return node;
        }

        boolean isEmpty() {
            return size == 0;
        }
    }
}
