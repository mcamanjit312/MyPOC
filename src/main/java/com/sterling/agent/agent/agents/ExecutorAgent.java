// agent/agents/ExecutorAgent.java
package com.sterling.agent.agent.agents;

import com.sterling.agent.oms.SterlingOmsClient;
import com.sterling.agent.oms.model.SterlingOrder;
import com.sterling.agent.state.OrderEvent;
import com.sterling.agent.state.OrderStateMachine;
import com.sterling.agent.workflow.ExecutionPlan;
import com.sterling.agent.workflow.WorkflowStep;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ExecutorAgent extends BaseAgent {
    
    private final SterlingOmsClient omsClient;
    private final OrderStateMachine stateMachine;
    
    public ExecutorAgent(SterlingOmsClient omsClient, OrderStateMachine stateMachine) {
        super("ExecutorAgent");
        this.omsClient = omsClient;
        this.stateMachine = stateMachine;
    }
    
    @Override
    public AgentResponse process(AgentRequest request) {
        logAgentAction("process", "Executing plan for order: " + request.getOrderNo());
        
        ExecutionPlan plan = (ExecutionPlan) request.getParameters().get("plan");
        if (plan == null) {
            return AgentResponse.error(request.getSessionId(), "No execution plan provided");
        }
        
        Map<String, Object> results = new HashMap<>();
        
        for (WorkflowStep step : plan.getSteps()) {
            try {
                Object result = executeStep(step, request);
                results.put(step.getStepType().name(), result);
                
                // Update state machine based on step execution
                updateOrderState(request.getOrderNo(), step, result);
                
            } catch (Exception e) {
                log.error("Step execution failed: {}", step.getStepType(), e);
                results.put(step.getStepType().name() + "_ERROR", e.getMessage());
                
                if (step.isRequired()) {
                    return AgentResponse.error(request.getSessionId(), 
                        "Failed to execute step: " + step.getDescription());
                }
            }
        }
        
        return AgentResponse.success(request.getSessionId(), "Plan executed successfully", results);
    }
    
    private Object executeStep(WorkflowStep step, AgentRequest request) {
        return switch (step.getStepType()) {
            case GET_ORDER_STATUS -> getOrderStatus(request.getOrderNo());
            case GET_SHIPMENT_TRACKING -> getShipmentTracking(request.getOrderNo());
            case INITIATE_RETURN -> initiateReturn(request.getOrderNo());
            case CANCEL_ORDER -> cancelOrder(request.getOrderNo());
            case SEND_NOTIFICATION -> sendNotification(request.getOrderNo());
            default -> null;
        };
    }
    
    private Object getOrderStatus(String orderNo) {
        SterlingOrder order = omsClient.getFullOrder(orderNo);
        if (order == null) {
            throw new RuntimeException("Order not found: " + orderNo);
        }
        return order;
    }
    
    private Object getShipmentTracking(String orderNo) {
        // Implement shipment tracking logic
        return Map.of("trackingNumber", "TRK123", "status", "In Transit");
    }
    
    private Object initiateReturn(String orderNo) {
        // Implement return initiation logic
        return Map.of("returnId", "RET" + orderNo, "status", "Initiated");
    }
    
    private Object cancelOrder(String orderNo) {
        // Implement cancellation logic
        return Map.of("orderNo", orderNo, "status", "Cancelled");
    }
    
    private Object sendNotification(String orderNo) {
        // Implement notification logic
        return Map.of("sent", true, "channel", "email");
    }
    
    private void updateOrderState(String orderNo, WorkflowStep step, Object result) {
        try {
            OrderEvent event = switch (step.getStepType()) {
                case GET_ORDER_STATUS -> null; // Read-only, no state change
                case INITIATE_RETURN -> OrderEvent.INITIATE_RETURN;
                case CANCEL_ORDER -> OrderEvent.CANCEL_ORDER;
                default -> null;
            };
            
            if (event != null && stateMachine.canTransition(orderNo, event)) {
                stateMachine.transition(orderNo, event, Map.of("step", step.getStepType().name()));
            }
        } catch (Exception e) {
            log.warn("Failed to update state for order {}: {}", orderNo, e.getMessage());
        }
    }
}