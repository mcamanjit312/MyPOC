// service/OrderSearchService.java - New service to search across all layers
package com.sterling.agent.service;

import com.sterling.agent.oms.SterlingOmsClient;
import com.sterling.agent.oms.model.SterlingOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OrderSearchService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderSearchService.class);
    
    private final RestTemplate restTemplate;
    private final SterlingOmsClient sterlingOmsClient;
    
    @Value("${hybris.api.url:}")
    private String hybrisApiUrl;
    
    @Value("${orderservice.api.url:}")
    private String orderServiceApiUrl;
    
    public OrderSearchService(SterlingOmsClient sterlingOmsClient) {
        this.restTemplate = new RestTemplate();
        this.sterlingOmsClient = sterlingOmsClient;
    }
    
    public OrderSearchResult searchOrderAcrossLayers(String orderNo) {
        log.info("Searching for order {} across all layers", orderNo);
        
        List<OrderSearchResult.LayerResult> results = new ArrayList<>();
        
        // 1. Search in Hybris
        OrderSearchResult.LayerResult hybrisResult = searchInHybris(orderNo);
        results.add(hybrisResult);
        
        // 2. Search in OrderService/APIM
        OrderSearchResult.LayerResult orderServiceResult = searchInOrderService(orderNo);
        results.add(orderServiceResult);
        
        // 3. Search in OMS
        OrderSearchResult.LayerResult omsResult = searchInOMS(orderNo);
        results.add(omsResult);
        
        // Determine the status and suggest next steps
        return new OrderSearchResult(orderNo, results, determineOrderStatus(results));
    }
    
    private OrderSearchResult.LayerResult searchInHybris(String orderNo) {
        log.debug("Searching for order {} in Hybris", orderNo);
        
        if (hybrisApiUrl == null || hybrisApiUrl.isBlank()) {
            return new OrderSearchResult.LayerResult(
                "Hybris",
                OrderSearchResult.LayerStatus.SKIPPED,
                "Hybris API not configured",
                null
            );
        }
        
        try {
            String url = hybrisApiUrl + "/orders/" + orderNo;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return new OrderSearchResult.LayerResult(
                    "Hybris",
                    OrderSearchResult.LayerStatus.FOUND,
                    "Order found in Hybris (Order Management System)",
                    null
                );
            } else if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                return new OrderSearchResult.LayerResult(
                    "Hybris",
                    OrderSearchResult.LayerStatus.NOT_FOUND,
                    "Order not found in Hybris",
                    null
                );
            }
            
            return new OrderSearchResult.LayerResult(
                "Hybris",
                OrderSearchResult.LayerStatus.ERROR,
                "Error querying Hybris: " + response.getStatusCode(),
                null
            );
            
        } catch (Exception e) {
            log.warn("Error searching Hybris for order {}: {}", orderNo, e.getMessage());
            return new OrderSearchResult.LayerResult(
                "Hybris",
                OrderSearchResult.LayerStatus.ERROR,
                "Unable to connect to Hybris: " + e.getMessage(),
                null
            );
        }
    }
    
    private OrderSearchResult.LayerResult searchInOrderService(String orderNo) {
        log.debug("Searching for order {} in OrderService/APIM", orderNo);
        
        if (orderServiceApiUrl == null || orderServiceApiUrl.isBlank()) {
            return new OrderSearchResult.LayerResult(
                "OrderService/APIM",
                OrderSearchResult.LayerStatus.SKIPPED,
                "OrderService API not configured",
                null
            );
        }
        
        try {
            String url = orderServiceApiUrl + "/orders/" + orderNo;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return new OrderSearchResult.LayerResult(
                    "OrderService/APIM",
                    OrderSearchResult.LayerStatus.FOUND,
                    "Order found in OrderService (API layer)",
                    null
                );
            } else if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                return new OrderSearchResult.LayerResult(
                    "OrderService/APIM",
                    OrderSearchResult.LayerStatus.NOT_FOUND,
                    "Order not found in OrderService",
                    null
                );
            }
            
            return new OrderSearchResult.LayerResult(
                "OrderService/APIM",
                OrderSearchResult.LayerStatus.ERROR,
                "Error querying OrderService: " + response.getStatusCode(),
                null
            );
            
        } catch (Exception e) {
            log.warn("Error searching OrderService for order {}: {}", orderNo, e.getMessage());
            return new OrderSearchResult.LayerResult(
                "OrderService/APIM",
                OrderSearchResult.LayerStatus.ERROR,
                "Unable to connect to OrderService: " + e.getMessage(),
                null
            );
        }
    }
    
    private OrderSearchResult.LayerResult searchInOMS(String orderNo) {
        log.debug("Searching for order {} in OMS", orderNo);
        
        try {
            SterlingOrder order = sterlingOmsClient.getFullOrder(orderNo);
            
            if (order != null) {
                return new OrderSearchResult.LayerResult(
                    "OMS",
                    OrderSearchResult.LayerStatus.FOUND,
                    "Order found in OMS (Order Management System) with status: " + 
                    (order.getStatus() != null ? order.getStatus() : "Unknown"),
                    order
                );
            } else {
                return new OrderSearchResult.LayerResult(
                    "OMS",
                    OrderSearchResult.LayerStatus.NOT_FOUND,
                    "Order not found in OMS",
                    null
                );
            }
            
        } catch (Exception e) {
            log.warn("Error searching OMS for order {}: {}", orderNo, e.getMessage());
            return new OrderSearchResult.LayerResult(
                "OMS",
                OrderSearchResult.LayerStatus.ERROR,
                "Unable to connect to OMS: " + e.getMessage(),
                null
            );
        }
    }
    
    private OrderStatus determineOrderStatus(List<OrderSearchResult.LayerResult> results) {
        boolean foundInAny = results.stream()
            .anyMatch(r -> r.getStatus() == OrderSearchResult.LayerStatus.FOUND);
        
        if (foundInAny) {
            return OrderStatus.FOUND;
        }
        
        boolean hasError = results.stream()
            .anyMatch(r -> r.getStatus() == OrderSearchResult.LayerStatus.ERROR);
        
        if (hasError) {
            return OrderStatus.SYSTEM_ERROR;
        }
        
        return OrderStatus.NOT_FOUND;
    }
    
    public enum OrderStatus {
        FOUND("Order exists in the system"),
        NOT_FOUND("Order not found in any layer - may not have been created"),
        SYSTEM_ERROR("Unable to verify order status due to system errors");
        
        private final String description;
        
        OrderStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() { return description; }
    }
    
    public static class OrderSearchResult {
        private final String orderNo;
        private final List<LayerResult> layerResults;
        private final OrderStatus overallStatus;
        
        public OrderSearchResult(String orderNo, List<LayerResult> layerResults, OrderStatus overallStatus) {
            this.orderNo = orderNo;
            this.layerResults = layerResults;
            this.overallStatus = overallStatus;
        }
        
        public String getOrderNo() { return orderNo; }
        public List<LayerResult> getLayerResults() { return layerResults; }
        public OrderStatus getOverallStatus() { return overallStatus; }
        
        public static class LayerResult {
            private final String layerName;
            private final LayerStatus status;
            private final String message;
            private final Object data;
            
            public LayerResult(String layerName, LayerStatus status, String message, Object data) {
                this.layerName = layerName;
                this.status = status;
                this.message = message;
                this.data = data;
            }
            
            public String getLayerName() { return layerName; }
            public LayerStatus getStatus() { return status; }
            public String getMessage() { return message; }
            public Object getData() { return data; }
        }
        
        public enum LayerStatus {
            FOUND("✅ Found"),
            NOT_FOUND("❌ Not Found"),
            ERROR("⚠️ Error"),
            SKIPPED("⏭️ Skipped");
            
            private final String icon;
            
            LayerStatus(String icon) {
                this.icon = icon;
            }
            
            public String getIcon() { return icon; }
        }
    }
}