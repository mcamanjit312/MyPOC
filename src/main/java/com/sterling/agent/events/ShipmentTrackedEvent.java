// events/ShipmentTrackedEvent.java
package com.sterling.agent.events;

import org.springframework.context.ApplicationEvent;

public class ShipmentTrackedEvent extends ApplicationEvent {
    
    private final String orderNo;
    private final String trackingNumber;
    private final String carrier;
    private final String status;
    
    public ShipmentTrackedEvent(Object source, String orderNo, String trackingNumber, String carrier, String status) {
        super(source);
        this.orderNo = orderNo;
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.status = status;
    }
    
    public String getOrderNo() { return orderNo; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getCarrier() { return carrier; }
    public String getStatus() { return status; }
    
    // Use parent's getTimestamp() method
}