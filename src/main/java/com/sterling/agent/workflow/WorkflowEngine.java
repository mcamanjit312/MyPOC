// workflow/WorkflowEngine.java
package com.sterling.agent.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WorkflowEngine {
    
    private static final Logger log = LoggerFactory.getLogger(WorkflowEngine.class);
    private final Map<String, WorkflowExecution> activeExecutions = new ConcurrentHashMap<>();
    
    @Async("workflowExecutor")
    public CompletableFuture<WorkflowExecution> execute(ExecutionPlan plan, String sessionId, String orderNo) {
        WorkflowExecution execution = new WorkflowExecution(plan, sessionId, orderNo);
        activeExecutions.put(execution.getExecutionId(), execution);
        
        log.info("Starting workflow execution: {} for order: {}", execution.getExecutionId(), orderNo);
        
        return CompletableFuture.supplyAsync(() -> {
            for (WorkflowStep step : plan.getSteps()) {
                try {
                    execution.startStep(step);
                    
                    // Simulate step execution (replace with actual execution logic)
                    Object result = executeStep(step, orderNo);
                    
                    execution.completeStep(step, result);
                    log.info("Step completed: {} for order: {}", step.getStepType(), orderNo);
                    
                } catch (Exception e) {
                    execution.failStep(step, e);
                    log.error("Step failed: {} for order: {}", step.getStepType(), orderNo, e);
                    
                    if (step.isRequired()) {
                        execution.setStatus(WorkflowExecution.Status.FAILED);
                        break;
                    }
                }
            }
            
            if (execution.getFailedSteps().isEmpty()) {
                execution.setStatus(WorkflowExecution.Status.COMPLETED);
            } else if (execution.getStatus() != WorkflowExecution.Status.FAILED) {
                execution.setStatus(WorkflowExecution.Status.COMPLETED_WITH_ERRORS);
            }
            
            execution.setEndTime();
            activeExecutions.remove(execution.getExecutionId());
            
            return execution;
        });
    }
    
    private Object executeStep(WorkflowStep step, String orderNo) {
        // Placeholder for actual step execution logic
        // This would call the appropriate service based on step type
        return Map.of(
            "step", step.getStepType().name(),
            "orderNo", orderNo,
            "status", "executed"
        );
    }
    
    public WorkflowExecution getExecution(String executionId) {
        return activeExecutions.get(executionId);
    }
    
    public Map<String, WorkflowExecution> getAllActiveExecutions() {
        return Map.copyOf(activeExecutions);
    }
}