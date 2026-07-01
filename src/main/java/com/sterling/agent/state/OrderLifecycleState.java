// state/OrderLifecycleState.java
package com.sterling.agent.state;

public enum OrderLifecycleState {
    // Initial states
    ORDER_CREATED("Order Created", false, true),
    PAYMENT_CONFIRMED("Payment Confirmed", false, true),
    
    // Processing states
    PROCESSING("Processing", false, false),
    PICKING("Picking in Progress", false, false),
    PACKING("Packing in Progress", false, false),
    
    // Fulfillment states
    SHIPPED("Shipped", false, false),
    IN_TRANSIT("In Transit", false, false),
    OUT_FOR_DELIVERY("Out for Delivery", false, true),
    
    // Terminal states
    DELIVERED("Delivered", true, true),
    COMPLETED("Completed", true, true),
    
    // Exception states
    DELAYED("Delayed", false, true),
    ON_HOLD("On Hold", false, true),
    
    // Return states
    RETURN_INITIATED("Return Initiated", false, true),
    RETURN_PICKED("Return Picked", false, false),
    RETURN_RECEIVED("Return Received", false, false),
    REFUND_PROCESSED("Refund Processed", false, true),
    
    // Cancellation
    CANCELLED("Cancelled", true, true);
    
    private final String description;
    private final boolean terminal;
    private final boolean customerActionable;
    
    OrderLifecycleState(String description, boolean terminal, boolean customerActionable) {
        this.description = description;
        this.terminal = terminal;
        this.customerActionable = customerActionable;
    }
    
    public String getDescription() { return description; }
    public boolean isTerminal() { return terminal; }
    public boolean isCustomerActionable() { return customerActionable; }
}