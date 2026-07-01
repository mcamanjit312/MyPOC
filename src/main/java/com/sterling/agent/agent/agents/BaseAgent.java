// agent/agents/BaseAgent.java
package com.sterling.agent.agent.agents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseAgent {
    
    protected final Logger log = LoggerFactory.getLogger(this.getClass());
    protected final String agentId;
    
    public BaseAgent(String agentId) {
        this.agentId = agentId;
    }
    
    public String getAgentId() {
        return agentId;
    }
    
    public abstract AgentResponse process(AgentRequest request);
    
    protected void logAgentAction(String action, String details) {
        log.info("[{}] Action: {} | Details: {}", agentId, action, details);
    }
}