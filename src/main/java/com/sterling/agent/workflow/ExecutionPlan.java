// workflow/ExecutionPlan.java
package com.sterling.agent.workflow;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ExecutionPlan {
    private final String planId;
    private final List<WorkflowStep> steps;
    private final Instant createdAt;
    private final String strategy;
    
    private ExecutionPlan(Builder builder) {
        this.planId = UUID.randomUUID().toString();
        this.steps = new ArrayList<>(builder.steps);
        this.createdAt = Instant.now();
        this.strategy = builder.strategy;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public String getPlanId() { return planId; }
    public List<WorkflowStep> getSteps() { return steps; }
    public Instant getCreatedAt() { return createdAt; }
    public String getStrategy() { return strategy; }
    
    public static class Builder {
        private List<WorkflowStep> steps = new ArrayList<>();
        private String strategy = "SEQUENTIAL";
        
        public Builder addStep(WorkflowStep step) {
            this.steps.add(step);
            return this;
        }
        
        public Builder strategy(String strategy) {
            this.strategy = strategy;
            return this;
        }
        
        public ExecutionPlan build() {
            return new ExecutionPlan(this);
        }
    }
}