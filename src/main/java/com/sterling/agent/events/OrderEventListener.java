// events/OrderEventListener.java
package com.sterling.agent.events;

import com.sterling.agent.state.OrderContext;
import com.sterling.agent.state.OrderStateMachine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OrderEventListener {
    
    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);
    private final OrderStateMachine stateMachine;
    
    public OrderEventListener(OrderStateMachine stateMachine) {
        this.stateMachine = stateMachine;
    }
    
    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("📦 Order Created Event: Order={}, Customer={}, Time={}", 
            event.getOrderNo(), event.getCustomerId(), Instant.ofEpochMilli(event.getTimestamp()));
        
        // Initialize order context
        OrderContext context = stateMachine.getOrCreateContext(event.getOrderNo());
        log.info("Order context initialized: {}", context.getStateSummary());
    }
    
    @EventListener
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        log.info("🔄 Order Status Changed: Order={}, {} -> {}, Source={}, Time={}", 
            event.getOrderNo(), event.getOldStatus(), event.getNewStatus(), 
            event.getSource(), Instant.ofEpochMilli(event.getTimestamp()));
        
        // Update state machine if needed
        // This could trigger additional workflows
    }
    
    @EventListener
    public void handleShipmentTracked(ShipmentTrackedEvent event) {
        log.info("📮 Shipment Tracked: Order={}, Tracking={}, Carrier={}, Status={}, Time={}", 
            event.getOrderNo(), event.getTrackingNumber(), event.getCarrier(), 
            event.getStatus(), Instant.ofEpochMilli(event.getTimestamp()));
        
        // Could trigger proactive notifications here
    }
    
    @EventListener
    public void handleAgentAction(AgentActionEvent event) {
        log.info("🤖 Agent Action: Session={}, Action={}, Result={}, Time={}", 
            event.getSessionId(), event.getAction(), event.getResult(), 
            Instant.ofEpochMilli(event.getTimestamp()));
        
        // Could be used for analytics and learning
    }
}