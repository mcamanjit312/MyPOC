// state/OrderContext.java
package com.sterling.agent.state;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderContext {
    
    private final String orderNo;
    private OrderLifecycleState currentState;
    private final List<StateTransition> history;
    private boolean terminalReached;
    private Instant createdAt;
    private Map<String, Object> metadata;
    
    public OrderContext(String orderNo) {
        this.orderNo = orderNo;
        this.currentState = OrderLifecycleState.ORDER_CREATED;
        this.history = new ArrayList<>();
        this.terminalReached = false;
        this.createdAt = Instant.now();
        this.metadata = Map.of();
        
        // Record initial state
        this.history.add(new StateTransition(null, currentState, null, Instant.now()));
    }
    
    public OrderLifecycleState updateState(OrderLifecycleState newState, OrderEvent event, Map<String, Object> metadata) {
        OrderLifecycleState previousState = this.currentState;
        this.currentState = newState;
        this.terminalReached = newState.isTerminal();
        this.metadata = metadata != null ? metadata : Map.of();
        
        this.history.add(new StateTransition(previousState, newState, event, Instant.now()));
        
        return previousState;
    }
    
    public String getOrderNo() { return orderNo; }
    public OrderLifecycleState getCurrentState() { return currentState; }
    public List<StateTransition> getHistory() { return new ArrayList<>(history); }
    public boolean isTerminalReached() { return terminalReached; }
    public Instant getCreatedAt() { return createdAt; }
    public Map<String, Object> getMetadata() { return metadata; }
    
    public String getStateSummary() {
        return String.format("Order %s | State: %s | Terminal: %s | Transitions: %d",
            orderNo, currentState.getDescription(), terminalReached, history.size());
    }
    
    // Inner class for transition history
    public static class StateTransition {
        private final OrderLifecycleState fromState;
        private final OrderLifecycleState toState;
        private final OrderEvent event;
        private final Instant timestamp;
        
        public StateTransition(OrderLifecycleState fromState, OrderLifecycleState toState, 
                               OrderEvent event, Instant timestamp) {
            this.fromState = fromState;
            this.toState = toState;
            this.event = event;
            this.timestamp = timestamp;
        }
        
        public OrderLifecycleState getFromState() { return fromState; }
        public OrderLifecycleState getToState() { return toState; }
        public OrderEvent getEvent() { return event; }
        public Instant getTimestamp() { return timestamp; }
        
        @Override
        public String toString() {
            return String.format("%s -> %s via %s at %s", 
                fromState, toState, event, timestamp);
        }
    }
}