// agent/agents/AgentRequest.java
package com.sterling.agent.agent.agents;

import java.util.Map;

public class AgentRequest {
    private final String sessionId;
    private final String orderNo;
    private final String message;
    private final Map<String, Object> context;
    private final Map<String, Object> parameters;
    
    private AgentRequest(Builder builder) {
        this.sessionId = builder.sessionId;
        this.orderNo = builder.orderNo;
        this.message = builder.message;
        this.context = builder.context;
        this.parameters = builder.parameters;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    // Getters
    public String getSessionId() { return sessionId; }
    public String getOrderNo() { return orderNo; }
    public String getMessage() { return message; }
    public Map<String, Object> getContext() { return context; }
    public Map<String, Object> getParameters() { return parameters; }
    
    public static class Builder {
        private String sessionId;
        private String orderNo;
        private String message;
        private Map<String, Object> context;
        private Map<String, Object> parameters;
        
        public Builder sessionId(String sessionId) { this.sessionId = sessionId; return this; }
        public Builder orderNo(String orderNo) { this.orderNo = orderNo; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder context(Map<String, Object> context) { this.context = context; return this; }
        public Builder parameters(Map<String, Object> parameters) { this.parameters = parameters; return this; }
        
        public AgentRequest build() {
            return new AgentRequest(this);
        }
    }
}