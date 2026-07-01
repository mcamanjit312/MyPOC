// state/OrderEvent.java
package com.sterling.agent.state;

public enum OrderEvent {
    // Order lifecycle events
    ORDER_PLACED,
    PAYMENT_RECEIVED,
    PAYMENT_FAILED,
    ORDER_CONFIRMED,
    
    // Processing events
    START_PROCESSING,
    START_PICKING,
    PICKING_COMPLETED,
    START_PACKING,
    PACKING_COMPLETED,
    
    // Shipping events
    SHIP_ORDER,
    UPDATE_TRACKING,
    MARK_IN_TRANSIT,
    SCHEDULE_DELIVERY,
    MARK_OUT_FOR_DELIVERY,
    
    // Delivery events
    DELIVERY_ATTEMPTED,
    DELIVERY_SUCCESSFUL,
    DELIVERY_FAILED,
    
    // Exception events
    ORDER_DELAYED,
    PLACE_ON_HOLD,
    RELEASE_FROM_HOLD,
    
    // Return events
    INITIATE_RETURN,
    SCHEDULE_RETURN_PICKUP,
    RETURN_PICKED,
    RETURN_RECEIVED,
    PROCESS_REFUND,
    
    // Terminal events
    CANCEL_ORDER,
    COMPLETE_ORDER
}