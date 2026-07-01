package com.sterling.agent.oms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.sterling.agent.oms.model.SterlingOrder;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory cache for Sterling OMS order data.
 * Orders are cached for 60 seconds by default.
 */
@Component
public class OrderCache {
    
    private static final Logger log = LoggerFactory.getLogger(OrderCache.class);
    private final Map<String, CachedOrder> cache = new ConcurrentHashMap<>();
    
    // Cache TTL in milliseconds (default 60 seconds)
    private final long ttlMillis = 60_000;
    
    public SterlingOrder get(String orderNo) {
        CachedOrder cached = cache.get(orderNo);
        if (cached == null) {
            return null;
        }
        
        // Check if cache entry has expired
        if (Instant.now().toEpochMilli() - cached.timestamp > ttlMillis) {
            log.debug("Cache expired for order: {}", orderNo);
            cache.remove(orderNo);
            return null;
        }
        
        log.debug("Cache HIT for order: {}", orderNo);
        return cached.order;
    }
    
    public void put(String orderNo, SterlingOrder order) {
        if (order != null) {
            cache.put(orderNo, new CachedOrder(order, Instant.now().toEpochMilli()));
            log.debug("Cache PUT for order: {}", orderNo);
        }
    }
    
    public void evict(String orderNo) {
        cache.remove(orderNo);
        log.debug("Cache EVICT for order: {}", orderNo);
    }
    
    public void clear() {
        cache.clear();
        log.debug("Cache cleared");
    }
    
    public long size() {
        return cache.size();
    }
    
    // Inner class to store order with timestamp
    private static class CachedOrder {
        final SterlingOrder order;
        final long timestamp;
        
        CachedOrder(SterlingOrder order, long timestamp) {
            this.order = order;
            this.timestamp = timestamp;
        }
    }
}