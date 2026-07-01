// workflow/WorkflowExecution.java
package com.sterling.agent.workflow;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WorkflowExecution {
    
    public enum Status {
        PENDING,
        RUNNING,
        COMPLETED,
        COMPLETED_WITH_ERRORS,
        FAILED,
        CANCELLED
    }
    
    private final String executionId;
    private final ExecutionPlan plan;
    private final String sessionId;
    private final String orderNo;
    private Status status;
    private Instant startTime;
    private Instant endTime;
    private final List<StepExecution> stepExecutions;
    private final List<WorkflowStep> failedSteps;
    private final Map<String, Object> results;
    
    public WorkflowExecution(ExecutionPlan plan, String sessionId, String orderNo) {
        this.executionId = UUID.randomUUID().toString();
        this.plan = plan;
        this.sessionId = sessionId;
        this.orderNo = orderNo;
        this.status = Status.PENDING;
        this.stepExecutions = new ArrayList<>();
        this.failedSteps = new ArrayList<>();
        this.results = new HashMap<>();
    }
    
    public void startStep(WorkflowStep step) {
        StepExecution stepExec = new StepExecution(step, Instant.now());
        stepExecutions.add(stepExec);
    }
    
    public void completeStep(WorkflowStep step, Object result) {
        StepExecution stepExec = findStepExecution(step);
        if (stepExec != null) {
            stepExec.complete(result);
            results.put(step.getStepType().name(), result);
        }
    }
    
    public void failStep(WorkflowStep step, Exception error) {
        StepExecution stepExec = findStepExecution(step);
        if (stepExec != null) {
            stepExec.fail(error);
            failedSteps.add(step);
        }
    }
    
    private StepExecution findStepExecution(WorkflowStep step) {
        return stepExecutions.stream()
            .filter(se -> se.getStep().getStepType() == step.getStepType())
            .findFirst()
            .orElse(null);
    }
    
    // Getters and setters
    public String getExecutionId() { return executionId; }
    public ExecutionPlan getPlan() { return plan; }
    public String getSessionId() { return sessionId; }
    public String getOrderNo() { return orderNo; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getStartTime() { return startTime; }
    public void setStartTime() { this.startTime = Instant.now(); }
    public Instant getEndTime() { return endTime; }
    public void setEndTime() { this.endTime = Instant.now(); }
    public List<StepExecution> getStepExecutions() { return stepExecutions; }
    public List<WorkflowStep> getFailedSteps() { return failedSteps; }
    public Map<String, Object> getResults() { return results; }
    
    // Inner class for step execution tracking
    public static class StepExecution {
        private final WorkflowStep step;
        private final Instant startTime;
        private Instant endTime;
        private Object result;
        private Exception error;
        private Status status;
        
        public StepExecution(WorkflowStep step, Instant startTime) {
            this.step = step;
            this.startTime = startTime;
            this.status = Status.RUNNING;
        }
        
        public void complete(Object result) {
            this.result = result;
            this.endTime = Instant.now();
            this.status = Status.COMPLETED;
        }
        
        public void fail(Exception error) {
            this.error = error;
            this.endTime = Instant.now();
            this.status = Status.FAILED;
        }
        
        public WorkflowStep getStep() { return step; }
        public Instant getStartTime() { return startTime; }
        public Instant getEndTime() { return endTime; }
        public Object getResult() { return result; }
        public Exception getError() { return error; }
        public Status getStatus() { return status; }
    }
}