package com.sterling.agent.controller;

import com.sterling.agent.agent.OmsAgent;
import com.sterling.agent.model.ChatRequest;
import com.sterling.agent.model.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing the Sterling OMS AI Agent.
 *
 * POST /api/chat
 *   Body:    { "sessionId": "user-123", "message": "Status of order EC264937405440?" }
 *   Returns: { "sessionId": "user-123", "reply": "...", "success": true }
 *
 * GET /api/health
 *   Returns: 200 OK
 *
 * Example cURL:
 *   curl -X POST http://localhost:8085/api/chat \
 *        -H "Content-Type: application/json" \
 *        -d '{"sessionId":"demo","message":"What is the status of order EC264937405440?"}'
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final OmsAgent omsAgent;

    public ChatController(OmsAgent omsAgent) {
        this.omsAgent = omsAgent;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ChatResponse.error(request.getSessionId(), "Message cannot be empty."));
        }

        log.info("Chat request  | session={} | message={}", request.getSessionId(), request.getMessage());

        try {
            String reply = omsAgent.chat(request.getSessionId(), request.getMessage());
            log.info("Chat response | session={} | reply length={}", request.getSessionId(), reply.length());
            return ResponseEntity.ok(ChatResponse.ok(request.getSessionId(), reply));

        } catch (Exception e) {
            log.error("Error processing chat for session {}: {}", request.getSessionId(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ChatResponse.error(request.getSessionId(), e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Sterling OMS Agent is running.");
    }
}
