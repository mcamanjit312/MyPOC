// cache/CacheStatistics.java
package com.sterling.agent.cache;

public record CacheStatistics(
    long hitCount,
    long missCount,
    long evictionCount,
    int currentSize,
    long ttlSeconds,
    int maxSize
) {
    public double getHitRate() {
        long total = hitCount + missCount;
        return total == 0 ? 0.0 : (double) hitCount / total * 100;
    }
    
    public String getSummary() {
        return String.format(
            "Cache Stats | Hits: %d | Misses: %d | Hit Rate: %.2f%% | Size: %d/%d | Evictions: %d",
            hitCount, missCount, getHitRate(), currentSize, maxSize, evictionCount
        );
    }
}