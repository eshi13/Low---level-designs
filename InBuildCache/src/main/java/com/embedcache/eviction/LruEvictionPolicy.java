package com.embedcache.eviction;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Least-recently-used eviction: doubly linked list + map for O(1) move-to-front.
 * <p>
 * Head = most recently used; tail = least recently used (eviction candidate).
 * Not thread-safe on its own; the cache holds a lock around all policy calls.
 *
 * @param <K> key type
 */
public final class LruEvictionPolicy<K> implements EvictionPolicy<K> {

    private final Map<K, Node<K>> nodes = new HashMap<>();
    private final Node<K> head = new Node<>(null);
    private final Node<K> tail = new Node<>(null);

    public LruEvictionPolicy() {
        head.next = tail;
        tail.prev = head;
    }

    @Override
    public void recordAccess(K key) {
        Node<K> node = nodes.get(key);
        if (node == null) {
            throw new IllegalStateException("Access recorded for unknown key: " + key);
        }
        moveToHead(node);
    }

    @Override
    public void recordInsert(K key) {
        if (nodes.containsKey(key)) {
            throw new IllegalStateException("Insert recorded for existing key: " + key);
        }
        Node<K> node = new Node<>(key);
        nodes.put(key, node);
        addToHead(node);
    }

    @Override
    public void recordRemoval(K key) {
        Node<K> node = nodes.remove(key);
        if (node != null) {
            unlink(node);
        }
    }

    @Override
    public K evictKey() {
        if (nodes.isEmpty()) {
            throw new NoSuchElementException("Nothing to evict");
        }
        Node<K> victim = tail.prev;
        unlink(victim);
        nodes.remove(victim.key);
        return victim.key;
    }

    @Override
    public int size() {
        return nodes.size();
    }

    @Override
    public void clear() {
        nodes.clear();
        head.next = tail;
        tail.prev = head;
    }

    private void moveToHead(Node<K> node) {
        unlink(node);
        addToHead(node);
    }

    private void addToHead(Node<K> node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    private void unlink(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }

    private static final class Node<K> {
        final K key;
        Node<K> prev;
        Node<K> next;

        Node(K key) {
            this.key = key;
        }
    }
}
