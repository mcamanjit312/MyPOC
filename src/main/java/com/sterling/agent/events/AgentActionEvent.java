// events/AgentActionEvent.java
package com.sterling.agent.events;

import org.springframework.context.ApplicationEvent;

public class AgentActionEvent extends ApplicationEvent {
    
    private final String sessionId;
    private final String action;
    private final String result;
    
    public AgentActionEvent(Object source, String sessionId, String action, String result) {
        super(source);
        this.sessionId = sessionId;
        this.action = action;
        this.result = result;
    }
    
    public String getSessionId() { return sessionId; }
    public String getAction() { return action; }
    public String getResult() { return result; }
    
    // Use parent's getTimestamp() method
}