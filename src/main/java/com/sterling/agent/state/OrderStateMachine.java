// state/OrderStateMachine.java
package com.sterling.agent.state;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderStateMachine {
    
    private static final Logger log = LoggerFactory.getLogger(OrderStateMachine.class);
    
    // Define valid transitions
    private final Map<OrderLifecycleState, Map<OrderEvent, OrderLifecycleState>> transitions;
    private final Map<String, OrderContext> orderContexts;
    
    public OrderStateMachine() {
        this.transitions = new EnumMap<>(OrderLifecycleState.class);
        this.orderContexts = new ConcurrentHashMap<>();
        initializeTransitions();
    }
    
    private void initializeTransitions() {
        // From ORDER_CREATED
        addTransition(OrderLifecycleState.ORDER_CREATED, OrderEvent.PAYMENT_RECEIVED, OrderLifecycleState.PAYMENT_CONFIRMED);
        addTransition(OrderLifecycleState.ORDER_CREATED, OrderEvent.PAYMENT_FAILED, OrderLifecycleState.ON_HOLD);
        addTransition(OrderLifecycleState.ORDER_CREATED, OrderEvent.CANCEL_ORDER, OrderLifecycleState.CANCELLED);
        
        // From PAYMENT_CONFIRMED
        addTransition(OrderLifecycleState.PAYMENT_CONFIRMED, OrderEvent.START_PROCESSING, OrderLifecycleState.PROCESSING);
        addTransition(OrderLifecycleState.PAYMENT_CONFIRMED, OrderEvent.PLACE_ON_HOLD, OrderLifecycleState.ON_HOLD);
        
        // Processing flow
        addTransition(OrderLifecycleState.PROCESSING, OrderEvent.START_PICKING, OrderLifecycleState.PICKING);
        addTransition(OrderLifecycleState.PICKING, OrderEvent.PICKING_COMPLETED, OrderLifecycleState.PACKING);
        addTransition(OrderLifecycleState.PACKING, OrderEvent.PACKING_COMPLETED, OrderLifecycleState.SHIPPED);
        
        // Shipping flow
        addTransition(OrderLifecycleState.SHIPPED, OrderEvent.UPDATE_TRACKING, OrderLifecycleState.IN_TRANSIT);
        addTransition(OrderLifecycleState.IN_TRANSIT, OrderEvent.SCHEDULE_DELIVERY, OrderLifecycleState.OUT_FOR_DELIVERY);
        addTransition(OrderLifecycleState.OUT_FOR_DELIVERY, OrderEvent.DELIVERY_SUCCESSFUL, OrderLifecycleState.DELIVERED);
        addTransition(OrderLifecycleState.OUT_FOR_DELIVERY, OrderEvent.DELIVERY_FAILED, OrderLifecycleState.DELAYED);
        
        // Exception handling
        addTransition(OrderLifecycleState.PROCESSING, OrderEvent.ORDER_DELAYED, OrderLifecycleState.DELAYED);
        addTransition(OrderLifecycleState.PICKING, OrderEvent.ORDER_DELAYED, OrderLifecycleState.DELAYED);
        addTransition(OrderLifecycleState.PACKING, OrderEvent.ORDER_DELAYED, OrderLifecycleState.DELAYED);
        addTransition(OrderLifecycleState.SHIPPED, OrderEvent.ORDER_DELAYED, OrderLifecycleState.DELAYED);
        addTransition(OrderLifecycleState.DELAYED, OrderEvent.RELEASE_FROM_HOLD, OrderLifecycleState.PROCESSING);
        
        // Return flow
        addTransition(OrderLifecycleState.DELIVERED, OrderEvent.INITIATE_RETURN, OrderLifecycleState.RETURN_INITIATED);
        addTransition(OrderLifecycleState.RETURN_INITIATED, OrderEvent.SCHEDULE_RETURN_PICKUP, OrderLifecycleState.RETURN_PICKED);
        addTransition(OrderLifecycleState.RETURN_PICKED, OrderEvent.RETURN_RECEIVED, OrderLifecycleState.RETURN_RECEIVED);
        addTransition(OrderLifecycleState.RETURN_RECEIVED, OrderEvent.PROCESS_REFUND, OrderLifecycleState.REFUND_PROCESSED);
        
        // Completion
        addTransition(OrderLifecycleState.DELIVERED, OrderEvent.COMPLETE_ORDER, OrderLifecycleState.COMPLETED);
        addTransition(OrderLifecycleState.REFUND_PROCESSED, OrderEvent.COMPLETE_ORDER, OrderLifecycleState.COMPLETED);
    }
    
    private void addTransition(OrderLifecycleState from, OrderEvent event, OrderLifecycleState to) {
        transitions.computeIfAbsent(from, k -> new EnumMap<>(OrderEvent.class)).put(event, to);
    }
    
    public OrderContext getOrCreateContext(String orderNo) {
        return orderContexts.computeIfAbsent(orderNo, k -> new OrderContext(orderNo));
    }
    
    public OrderContext getContext(String orderNo) {
        return orderContexts.get(orderNo);
    }
    
    public synchronized OrderLifecycleState transition(String orderNo, OrderEvent event, Map<String, Object> metadata) {
        OrderContext context = getOrCreateContext(orderNo);
        OrderLifecycleState currentState = context.getCurrentState();
        
        Map<OrderEvent, OrderLifecycleState> allowedTransitions = transitions.get(currentState);
        
        if (allowedTransitions == null || !allowedTransitions.containsKey(event)) {
            throw new StateTransitionException(
                String.format("Invalid transition from %s via event %s for order %s", 
                    currentState, event, orderNo)
            );
        }
        
        OrderLifecycleState newState = allowedTransitions.get(event);
        
        // Validate transition
        if (newState.isTerminal() && context.isTerminalReached()) {
            throw new StateTransitionException(
                String.format("Cannot transition from terminal state %s for order %s", currentState, orderNo)
            );
        }
        
        // Execute transition
        OrderLifecycleState previousState = context.updateState(newState, event, metadata);
        
        log.info("Order {} transitioned: {} -> {} via {}", orderNo, previousState, newState, event);
        
        return newState;
    }
    
    public boolean canTransition(String orderNo, OrderEvent event) {
        OrderContext context = getContext(orderNo);
        if (context == null) return true;
        
        Map<OrderEvent, OrderLifecycleState> allowed = transitions.get(context.getCurrentState());
        return allowed != null && allowed.containsKey(event);
    }
    
    public Set<OrderEvent> getAvailableEvents(String orderNo) {
        OrderContext context = getContext(orderNo);
        if (context == null) return Set.of();
        
        Map<OrderEvent, OrderLifecycleState> allowed = transitions.get(context.getCurrentState());
        return allowed != null ? allowed.keySet() : Set.of();
    }
}