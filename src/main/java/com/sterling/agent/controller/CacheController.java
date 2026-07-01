// controller/CacheController.java
package com.sterling.agent.controller;

import com.sterling.agent.cache.CacheStatistics;
import com.sterling.agent.cache.EnhancedOrderCache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cache")
public class CacheController {
    
    private final EnhancedOrderCache cache;
    
    public CacheController(EnhancedOrderCache cache) {
        this.cache = cache;
    }
    
    @GetMapping("/stats")
    public ResponseEntity<CacheStatistics> getStats() {
        return ResponseEntity.ok(cache.getStatistics());
    }
    
    @DeleteMapping("/{orderNo}")
    public ResponseEntity<Map<String, String>> evict(@PathVariable String orderNo) {
        cache.evict(orderNo);
        return ResponseEntity.ok(Map.of("message", "Order evicted from cache: " + orderNo));
    }
    
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, String>> clear() {
        cache.clear();
        return ResponseEntity.ok(Map.of("message", "Cache cleared successfully"));
    }
    
    @GetMapping("/size")
    public ResponseEntity<Map<String, Integer>> getSize() {
        return ResponseEntity.ok(Map.of("size", cache.getStatistics().currentSize()));
    }
}