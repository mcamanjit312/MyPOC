// workflow/WorkflowStep.java
package com.sterling.agent.workflow;

import java.util.Map;

public class WorkflowStep {
    private final StepType stepType;
    private final String orderNo;
    private final String description;
    private final boolean required;
    private final int retryCount;
    private final Map<String, Object> parameters;
    
    private WorkflowStep(Builder builder) {
        this.stepType = builder.stepType;
        this.orderNo = builder.orderNo;
        this.description = builder.description;
        this.required = builder.required;
        this.retryCount = builder.retryCount;
        this.parameters = builder.parameters;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    // Getters
    public StepType getStepType() { return stepType; }
    public String getOrderNo() { return orderNo; }
    public String getDescription() { return description; }
    public boolean isRequired() { return required; }
    public int getRetryCount() { return retryCount; }
    public Map<String, Object> getParameters() { return parameters; }
    
    public static class Builder {
        private StepType stepType;
        private String orderNo;
        private String description;
        private boolean required = true;
        private int retryCount = 3;
        private Map<String, Object> parameters = Map.of();
        
        public Builder stepType(StepType stepType) { this.stepType = stepType; return this; }
        public Builder orderNo(String orderNo) { this.orderNo = orderNo; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder required(boolean required) { this.required = required; return this; }
        public Builder retryCount(int retryCount) { this.retryCount = retryCount; return this; }
        public Builder parameters(Map<String, Object> parameters) { this.parameters = parameters; return this; }
        
        public WorkflowStep build() {
            return new WorkflowStep(this);
        }
    }
}