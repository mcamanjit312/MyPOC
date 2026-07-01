// service/OrderTrackerService.java - New service for tracking only
package com.sterling.agent.service;

import com.sterling.agent.oms.SterlingOmsClient;
import com.sterling.agent.oms.model.SterlingOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderTrackerService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderTrackerService.class);
    
    private final SterlingOmsClient sterlingClient;
    private final Map<String, OrderTrackingInfo> trackedOrders = new ConcurrentHashMap<>();
    
    public OrderTrackerService(SterlingOmsClient sterlingClient) {
        this.sterlingClient = sterlingClient;
    }
    
    public OrderTrackingInfo trackOrder(String orderNo) {
        log.info("Tracking order: {}", orderNo);
        
        SterlingOrder order = sterlingClient.getFullOrder(orderNo);
        
        OrderTrackingInfo trackingInfo = new OrderTrackingInfo();
        trackingInfo.setOrderNo(orderNo);
        trackingInfo.setTimestamp(Instant.now());
        
        if (order != null) {
            trackingInfo.setFound(true);
            trackingInfo.setStatus(order.getStatus());
            trackingInfo.setOrderDate(order.getOrderDate());
            trackingInfo.setPaymentStatus(order.getPaymentStatus());
            trackingInfo.setHoldFlag(order.getHoldFlag());
            trackingInfo.setProductLines(order.getProductLines().size());
            trackedOrders.put(orderNo, trackingInfo);
        } else {
            trackingInfo.setFound(false);
        }
        
        return trackingInfo;
    }
    
    public static class OrderTrackingInfo {
        private String orderNo;
        private boolean found;
        private String status;
        private String orderDate;
        private String paymentStatus;
        private String holdFlag;
        private int productLines;
        private Instant timestamp;
        
        // Getters and setters
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        
        public boolean isFound() { return found; }
        public void setFound(boolean found) { this.found = found; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getOrderDate() { return orderDate; }
        public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
        
        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
        
        public String getHoldFlag() { return holdFlag; }
        public void setHoldFlag(String holdFlag) { this.holdFlag = holdFlag; }
        
        public int getProductLines() { return productLines; }
        public void setProductLines(int productLines) { this.productLines = productLines; }
        
        public Instant getTimestamp() { return timestamp; }
        public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    }
}