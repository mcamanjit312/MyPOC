// events/OrderEventPublisher.java
package com.sterling.agent.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {
    
    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);
    private final ApplicationEventPublisher applicationEventPublisher;
    
    public OrderEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
    
    public void publishOrderCreated(String orderNo, String customerId) {
        OrderCreatedEvent event = new OrderCreatedEvent(this, orderNo, customerId);
        applicationEventPublisher.publishEvent(event);
        log.info("Published OrderCreatedEvent for order: {}", orderNo);
    }
    
    public void publishOrderStatusChanged(String orderNo, String oldStatus, String newStatus, String source) {
        OrderStatusChangedEvent event = new OrderStatusChangedEvent(this, orderNo, oldStatus, newStatus, source);
        applicationEventPublisher.publishEvent(event);
        log.info("Published OrderStatusChangedEvent for order: {} ({} -> {})", orderNo, oldStatus, newStatus);
    }
    
    public void publishShipmentTracked(String orderNo, String trackingNumber, String carrier, String status) {
        ShipmentTrackedEvent event = new ShipmentTrackedEvent(this, orderNo, trackingNumber, carrier, status);
        applicationEventPublisher.publishEvent(event);
        log.info("Published ShipmentTrackedEvent for order: {}", orderNo);
    }
    
    public void publishAgentAction(String sessionId, String action, String result) {
        AgentActionEvent event = new AgentActionEvent(this, sessionId, action, result);
        applicationEventPublisher.publishEvent(event);
        log.info("Published AgentActionEvent for session: {}", sessionId);
    }
}