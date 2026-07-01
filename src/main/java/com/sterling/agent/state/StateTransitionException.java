// state/StateTransitionException.java
package com.sterling.agent.state;

public class StateTransitionException extends RuntimeException {
    
    public StateTransitionException(String message) {
        super(message);
    }
    
    public StateTransitionException(String message, Throwable cause) {
        super(message, cause);
    }
}