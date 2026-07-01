// cache/EnhancedOrderCache.java - Ensure this is complete
package com.sterling.agent.cache;

import com.sterling.agent.oms.model.SterlingOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class EnhancedOrderCache {
    
    private static final Logger log = LoggerFactory.getLogger(EnhancedOrderCache.class);
    
    private final Map<String, CachedOrder> cache;
    private final ScheduledExecutorService cleanupExecutor;
    private final AtomicLong hitCount = new AtomicLong(0);
    private final AtomicLong missCount = new AtomicLong(0);
    private final AtomicLong evictionCount = new AtomicLong(0);
    
    @Value("${cache.order.ttl:60}")
    private long ttlSeconds;
    
    @Value("${cache.order.max-size:100}")
    private int maxSize;
    
    public EnhancedOrderCache() {
        this.cache = new ConcurrentHashMap<>();
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor();
        
        // Schedule periodic cleanup of expired entries
        cleanupExecutor.scheduleAtFixedRate(this::cleanupExpiredEntries, 30, 30, TimeUnit.SECONDS);
        
        log.info("EnhancedOrderCache initialized with TTL={}s, MaxSize={}", ttlSeconds, maxSize);
    }
    
    public SterlingOrder get(String orderNo) {
        CachedOrder cached = cache.get(orderNo);
        
        if (cached == null) {
            missCount.incrementAndGet();
            log.debug("Cache MISS for order: {}", orderNo);
            return null;
        }
        
        if (cached.isExpired(ttlSeconds)) {
            missCount.incrementAndGet();
            cache.remove(orderNo);
            evictionCount.incrementAndGet();
            log.debug("Cache EXPIRED for order: {}", orderNo);
            return null;
        }
        
        hitCount.incrementAndGet();
        cached.recordAccess();
        log.debug("Cache HIT for order: {} (accessed {} times)", orderNo, cached.getAccessCount());
        
        return cached.getOrder();
    }
    
    public void put(String orderNo, SterlingOrder order) {
        if (order == null) return;
        
        // Evict oldest if cache is full
        if (cache.size() >= maxSize) {
            evictOldestEntry();
        }
        
        CachedOrder cachedOrder = new CachedOrder(order);
        cache.put(orderNo, cachedOrder);
        log.info("Cache PUT for order: {} (cache size: {})", orderNo, cache.size());
    }
    
    public void evict(String orderNo) {
        if (cache.remove(orderNo) != null) {
            evictionCount.incrementAndGet();
            log.info("Cache EVICT for order: {}", orderNo);
        }
    }
    
    public void clear() {
        cache.clear();
        log.info("Cache cleared");
    }
    
    public CacheStatistics getStatistics() {
        return new CacheStatistics(
            hitCount.get(),
            missCount.get(),
            evictionCount.get(),
            cache.size(),
            ttlSeconds,
            maxSize
        );
    }
    
    private void cleanupExpiredEntries() {
        int beforeSize = cache.size();
        cache.entrySet().removeIf(entry -> entry.getValue().isExpired(ttlSeconds));
        int afterSize = cache.size();
        
        if (beforeSize > afterSize) {
            log.debug("Cleaned up {} expired entries", beforeSize - afterSize);
        }
    }
    
    private void evictOldestEntry() {
        cache.entrySet().stream()
            .min(Map.Entry.comparingByValue())
            .ifPresent(entry -> {
                cache.remove(entry.getKey());
                evictionCount.incrementAndGet();
                log.debug("Evicted oldest entry: {}", entry.getKey());
            });
    }
    
    // Inner class for cached order with metadata
    private static class CachedOrder implements Comparable<CachedOrder> {
        private final SterlingOrder order;
        private final Instant createdAt;
        private Instant lastAccessedAt;
        private long accessCount;
        
        public CachedOrder(SterlingOrder order) {
            this.order = order;
            this.createdAt = Instant.now();
            this.lastAccessedAt = createdAt;
            this.accessCount = 0;
        }
        
        public SterlingOrder getOrder() { return order; }
        
        public boolean isExpired(long ttlSeconds) {
            return Instant.now().isAfter(createdAt.plusSeconds(ttlSeconds));
        }
        
        public void recordAccess() {
            this.lastAccessedAt = Instant.now();
            this.accessCount++;
        }
        
        public long getAccessCount() { return accessCount; }
        
        @Override
        public int compareTo(CachedOrder other) {
            return this.lastAccessedAt.compareTo(other.lastAccessedAt);
        }
    }
}