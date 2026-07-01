// controller/InventoryController.java
package com.sterling.agent.controller;

import com.sterling.agent.service.InventoryCheckService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);
    private final InventoryCheckService inventoryCheckService;
    
    public InventoryController(InventoryCheckService inventoryCheckService) {
        this.inventoryCheckService = inventoryCheckService;
        log.info("InventoryController initialized");
    }
    
    @PostMapping("/check")
    public ResponseEntity<InventoryCheckService.InventoryCheckResult> checkInventory(
            @RequestBody Map<String, String> request) {
        
        String pincode = request.get("pincode");
        String itemId = request.get("itemId");
        
        log.info("Inventory check request: pincode={}, itemId={}", pincode, itemId);
        
        InventoryCheckService.InventoryCheckResult result = 
            inventoryCheckService.checkInventory(pincode, itemId);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/availability/{pincode}/{itemId}")
    public ResponseEntity<String> checkAvailability(
            @PathVariable String pincode,
            @PathVariable String itemId) {
        
        log.info("Availability check: pincode={}, itemId={}", pincode, itemId);
        
        InventoryCheckService.InventoryCheckResult result = 
            inventoryCheckService.checkInventory(pincode, itemId);
        
        return ResponseEntity.ok(result.getFormattedResponse());
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "Inventory service is running",
            "service", "InventoryCheckService"
        ));
    }
}