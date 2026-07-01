package com.sterling.agent.model;

/**
 * Incoming chat request from the caller.
 *
 * sessionId – ties messages to a conversation so the agent remembers context.
 *             Use a UUID per user session, or a user/ticket ID.
 * message   – the user's natural language query.
 *
 * Example:
 *   {
 *     "sessionId": "user-42",
 *     "message": "What is the status of line 2 for order EC264937405440?"
 *   }
 */
public class ChatRequest {

    /** Unique session identifier. Defaults to "default" if omitted. */
    private String sessionId = "default";

    /** The user's natural language question. */
    private String message;

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
