// workflow/StepType.java
package com.sterling.agent.workflow;

public enum StepType {
    GET_ORDER_STATUS,
    GET_SHIPMENT_TRACKING,
    GET_ORDER_TOTAL,
    GET_ORDER_LINES,
    GET_LINE_STATUS,
    INITIATE_RETURN,
    CANCEL_ORDER,
    UPDATE_DELIVERY_PREFERENCES,
    SEND_NOTIFICATION,
    ESCALATE_TO_SUPPORT,
    VALIDATE_ORDER,
    CALCULATE_ETA
}