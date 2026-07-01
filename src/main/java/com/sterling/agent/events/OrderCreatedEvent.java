// events/OrderCreatedEvent.java
package com.sterling.agent.events;

import org.springframework.context.ApplicationEvent;

public class OrderCreatedEvent extends ApplicationEvent {
    
    private final String orderNo;
    private final String customerId;
    
    public OrderCreatedEvent(Object source, String orderNo, String customerId) {
        super(source);
        this.orderNo = orderNo;
        this.customerId = customerId;
    }
    
    public String getOrderNo() { return orderNo; }
    public String getCustomerId() { return customerId; }
    
    // Use ApplicationEvent's built-in getTimestamp() instead of custom field
    // The parent class already provides timestamp via getTimestamp()
}