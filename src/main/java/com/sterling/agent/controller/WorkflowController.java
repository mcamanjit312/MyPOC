// controller/WorkflowController.java
package com.sterling.agent.controller;

import com.sterling.agent.agent.agents.AgentRequest;
import com.sterling.agent.agent.agents.SupervisorAgent;
import com.sterling.agent.workflow.WorkflowEngine;
import com.sterling.agent.workflow.WorkflowExecution;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
    
    private final SupervisorAgent supervisorAgent;
    private final WorkflowEngine workflowEngine;
    
    public WorkflowController(SupervisorAgent supervisorAgent, WorkflowEngine workflowEngine) {
        this.supervisorAgent = supervisorAgent;
        this.workflowEngine = workflowEngine;
    }
    
    @PostMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeWorkflow(@RequestBody Map<String, String> request) {
        String sessionId = request.getOrDefault("sessionId", "default");
        String orderNo = request.get("orderNo");
        String message = request.getOrDefault("message", "Get order status");
        
        AgentRequest agentRequest = AgentRequest.builder()
            .sessionId(sessionId)
            .orderNo(orderNo)
            .message(message)
            .build();
        
        var response = supervisorAgent.process(agentRequest);
        
        return ResponseEntity.ok(Map.of(
            "sessionId", sessionId,
            "success", response.isSuccess(),
            "message", response.getMessage(),
            "data", response.getData()
        ));
    }
    
    @GetMapping("/execution/{executionId}")
    public ResponseEntity<WorkflowExecution> getExecution(@PathVariable String executionId) {
        WorkflowExecution execution = workflowEngine.getExecution(executionId);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(execution);
    }
    
    @GetMapping("/active")
    public ResponseEntity<Map<String, WorkflowExecution>> getActiveExecutions() {
        return ResponseEntity.ok(workflowEngine.getAllActiveExecutions());
    }
}