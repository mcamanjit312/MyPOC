// events/OrderStatusChangedEvent.java
package com.sterling.agent.events;

import org.springframework.context.ApplicationEvent;

public class OrderStatusChangedEvent extends ApplicationEvent {
    
    private final String orderNo;
    private final String oldStatus;
    private final String newStatus;
    private final String source;
    
    public OrderStatusChangedEvent(Object source, String orderNo, String oldStatus, String newStatus, String sourceSystem) {
        super(source);
        this.orderNo = orderNo;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.source = sourceSystem;
    }
    
    public String getOrderNo() { return orderNo; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public String getSource() { return source; }
    
    // Use parent's getTimestamp() method
}