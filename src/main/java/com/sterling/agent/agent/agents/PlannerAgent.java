// agent/agents/PlannerAgent.java
package com.sterling.agent.agent.agents;

import com.sterling.agent.state.OrderContext;
import com.sterling.agent.state.OrderStateMachine;
import com.sterling.agent.workflow.ExecutionPlan;
import com.sterling.agent.workflow.WorkflowStep;
import com.sterling.agent.workflow.StepType;
import org.springframework.stereotype.Component;

@Component
public class PlannerAgent extends BaseAgent {
    
    private final OrderStateMachine stateMachine;
    
    public PlannerAgent(OrderStateMachine stateMachine) {
        super("PlannerAgent");
        this.stateMachine = stateMachine;
    }
    
    @Override
    public AgentResponse process(AgentRequest request) {
        logAgentAction("process", "Creating plan for: " + request.getMessage());
        
        try {
            ExecutionPlan plan = createPlan(request);
            return AgentResponse.success(
                request.getSessionId(),
                "Plan created successfully",
                plan
            );
        } catch (Exception e) {
            log.error("Failed to create plan", e);
            return AgentResponse.error(request.getSessionId(), e.getMessage());
        }
    }
    
    private ExecutionPlan createPlan(AgentRequest request) {
        String message = request.getMessage().toLowerCase();
        String orderNo = request.getOrderNo();
        
        ExecutionPlan.Builder planBuilder = ExecutionPlan.builder();
        
        // Determine intent and build plan
        if (message.contains("status") || message.contains("track")) {
            planBuilder.addStep(createStatusStep(orderNo));
        }
        
        if (message.contains("delivery") || message.contains("shipping")) {
            planBuilder.addStep(createDeliveryStep(orderNo));
        }
        
        if (message.contains("return") || message.contains("refund")) {
            planBuilder.addStep(createReturnStep(orderNo));
        }
        
        if (message.contains("cancel")) {
            planBuilder.addStep(createCancellationStep(orderNo));
        }
        
        // Get current order state for context-aware planning
        OrderContext context = stateMachine.getContext(orderNo);
        if (context != null && context.getCurrentState().isCustomerActionable()) {
            planBuilder.addStep(createNotificationStep(orderNo));
        }
        
        return planBuilder.build();
    }
    
    private WorkflowStep createStatusStep(String orderNo) {
        return WorkflowStep.builder()
            .stepType(StepType.GET_ORDER_STATUS)
            .orderNo(orderNo)
            .description("Retrieve current order status")
            .build();
    }
    
    private WorkflowStep createDeliveryStep(String orderNo) {
        return WorkflowStep.builder()
            .stepType(StepType.GET_SHIPMENT_TRACKING)
            .orderNo(orderNo)
            .description("Get delivery tracking information")
            .build();
    }
    
    private WorkflowStep createReturnStep(String orderNo) {
        return WorkflowStep.builder()
            .stepType(StepType.INITIATE_RETURN)
            .orderNo(orderNo)
            .description("Initiate return process")
            .build();
    }
    
    private WorkflowStep createCancellationStep(String orderNo) {
        return WorkflowStep.builder()
            .stepType(StepType.CANCEL_ORDER)
            .orderNo(orderNo)
            .description("Cancel order")
            .build();
    }
    
    private WorkflowStep createNotificationStep(String orderNo) {
        return WorkflowStep.builder()
            .stepType(StepType.SEND_NOTIFICATION)
            .orderNo(orderNo)
            .description("Send proactive notification")
            .build();
    }
}