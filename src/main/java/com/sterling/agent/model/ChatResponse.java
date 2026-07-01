package com.sterling.agent.model;

/**
 * Response returned to the caller after the agent processes a message.
 */
public class ChatResponse {

    private String sessionId;
    private String reply;
    private boolean success;
    private String error;

    // ── Constructors ──────────────────────────────────────────────────────────

    public ChatResponse() {}

    public ChatResponse(String sessionId, String reply, boolean success, String error) {
        this.sessionId = sessionId;
        this.reply     = reply;
        this.success   = success;
        this.error     = error;
    }

    // ── Static factory helpers ────────────────────────────────────────────────

    public static ChatResponse ok(String sessionId, String reply) {
        return new ChatResponse(sessionId, reply, true, null);
    }

    public static ChatResponse error(String sessionId, String errorMsg) {
        return new ChatResponse(
            sessionId,
            "Sorry, I encountered an error while processing your request.",
            false,
            errorMsg
        );
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getSessionId()            { return sessionId; }
    public void   setSessionId(String v)    { this.sessionId = v; }

    public String getReply()                { return reply; }
    public void   setReply(String v)        { this.reply = v; }

    public boolean isSuccess()              { return success; }
    public void    setSuccess(boolean v)    { this.success = v; }

    public String getError()                { return error; }
    public void   setError(String v)        { this.error = v; }
}
