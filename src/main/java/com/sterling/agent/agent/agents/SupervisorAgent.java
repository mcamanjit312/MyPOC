// agent/agents/SupervisorAgent.java
package com.sterling.agent.agent.agents;

import com.sterling.agent.cache.EnhancedOrderCache;
import com.sterling.agent.events.OrderEventPublisher;
import com.sterling.agent.workflow.WorkflowEngine;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SupervisorAgent extends BaseAgent {
    
    private final PlannerAgent plannerAgent;
    private final ExecutorAgent executorAgent;
    private final WorkflowEngine workflowEngine;
    private final EnhancedOrderCache cache;
    private final OrderEventPublisher eventPublisher;
    private final Map<String, AgentResponse> sessionResults;
    
    public SupervisorAgent(PlannerAgent plannerAgent, ExecutorAgent executorAgent,
                          WorkflowEngine workflowEngine, EnhancedOrderCache cache,
                          OrderEventPublisher eventPublisher) {
        super("SupervisorAgent");
        this.plannerAgent = plannerAgent;
        this.executorAgent = executorAgent;
        this.workflowEngine = workflowEngine;
        this.cache = cache;
        this.eventPublisher = eventPublisher;
        this.sessionResults = new ConcurrentHashMap<>();
    }
    
    @Override
    public AgentResponse process(AgentRequest request) {
        logAgentAction("orchestrate", "Starting orchestration for session: " + request.getSessionId());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. Check cache for existing order data
            if (request.getOrderNo() != null) {
                var cachedOrder = cache.get(request.getOrderNo());
                if (cachedOrder != null) {
                    logAgentAction("cache", "Using cached order data for: " + request.getOrderNo());
                }
            }
            
            // 2. Create execution plan
            AgentResponse planResponse = plannerAgent.process(request);
            if (!planResponse.isSuccess()) {
                return planResponse;
            }
            
            // 3. Execute the plan
            AgentRequest executionRequest = AgentRequest.builder()
                .sessionId(request.getSessionId())
                .orderNo(request.getOrderNo())
                .parameters(Map.of("plan", planResponse.getData()))
                .build();
            
            AgentResponse executionResponse = executorAgent.process(executionRequest);
            
            // 4. Store result for this session
            sessionResults.put(request.getSessionId(), executionResponse);
            
            // 5. Publish agent action event for analytics
            eventPublisher.publishAgentAction(
                request.getSessionId(),
                "orchestrate",
                executionResponse.isSuccess() ? "success" : "failure"
            );
            
            long processingTime = System.currentTimeMillis() - startTime;
            logAgentAction("complete", "Orchestration completed in " + processingTime + "ms");
            
            return executionResponse;
            
        } catch (Exception e) {
            log.error("Orchestration failed", e);
            eventPublisher.publishAgentAction(
                request.getSessionId(),
                "orchestrate",
                "error: " + e.getMessage()
            );
            return AgentResponse.error(request.getSessionId(), e.getMessage());
        }
    }
    
    public AgentResponse getSessionResult(String sessionId) {
        return sessionResults.get(sessionId);
    }
    
    public void clearSession(String sessionId) {
        sessionResults.remove(sessionId);
    }
}