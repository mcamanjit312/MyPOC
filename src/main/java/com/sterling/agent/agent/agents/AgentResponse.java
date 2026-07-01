// agent/agents/AgentResponse.java
package com.sterling.agent.agent.agents;

public class AgentResponse {
    private final String sessionId;
    private final String message;
    private final boolean success;
    private final Object data;
    private final String error;
    private final long processingTimeMs;
    
    private AgentResponse(Builder builder) {
        this.sessionId = builder.sessionId;
        this.message = builder.message;
        this.success = builder.success;
        this.data = builder.data;
        this.error = builder.error;
        this.processingTimeMs = builder.processingTimeMs;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static AgentResponse success(String sessionId, String message, Object data) {
        return builder()
            .sessionId(sessionId)
            .message(message)
            .success(true)
            .data(data)
            .processingTimeMs(System.currentTimeMillis())
            .build();
    }
    
    public static AgentResponse error(String sessionId, String error) {
        return builder()
            .sessionId(sessionId)
            .message("Error processing request")
            .success(false)
            .error(error)
            .processingTimeMs(System.currentTimeMillis())
            .build();
    }
    
    // Getters
    public String getSessionId() { return sessionId; }
    public String getMessage() { return message; }
    public boolean isSuccess() { return success; }
    public Object getData() { return data; }
    public String getError() { return error; }
    public long getProcessingTimeMs() { return processingTimeMs; }
    
    public static class Builder {
        private String sessionId;
        private String message;
        private boolean success;
        private Object data;
        private String error;
        private long processingTimeMs;
        
        public Builder sessionId(String sessionId) { this.sessionId = sessionId; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder success(boolean success) { this.success = success; return this; }
        public Builder data(Object data) { this.data = data; return this; }
        public Builder error(String error) { this.error = error; return this; }
        public Builder processingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; return this; }
        
        public AgentResponse build() {
            return new AgentResponse(this);
        }
    }
}