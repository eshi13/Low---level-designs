package com.embedcache;

/**
 * Value wrapper stored in the map, including optional absolute expiry time.
 *
 * @param <V> value type
 */
final class CacheEntry<V> {

    private V value;
    /** Absolute expiry epoch millis; {@code -1} means never expires. */
    private long expireAtMillis;

    CacheEntry(V value, long expireAtMillis) {
        this.value = value;
        this.expireAtMillis = expireAtMillis;
    }

    boolean isExpired() {
        return expireAtMillis >= 0 && System.currentTimeMillis() >= expireAtMillis;
    }

    V getValue() {
        return value;
    }

    void setValue(V value) {
        this.value = value;
    }

    long getExpireAtMillis() {
        return expireAtMillis;
    }

    void setExpireAtMillis(long expireAtMillis) {
        this.expireAtMillis = expireAtMillis;
    }
}
