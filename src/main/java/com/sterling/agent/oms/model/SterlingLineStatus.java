package com.sterling.agent.oms.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * A single status entry from OrderLine > OrderStatuses > OrderStatus.
 * Contains the status code and translates it to plain English.
 */
public class SterlingLineStatus {

    private String status;
    private String statusDate;
    private String statusQty;
    private String expectedShipmentDate;

    public String getStatus()               { return status; }
    public void   setStatus(String v)               { this.status = v; }

    public String getStatusDate()           { return statusDate; }
    public void   setStatusDate(String v)           { this.statusDate = v; }

    public String getStatusQty()            { return statusQty; }
    public void   setStatusQty(String v)            { this.statusQty = v; }

    public String getExpectedShipmentDate() { return expectedShipmentDate; }
    public void   setExpectedShipmentDate(String v) { this.expectedShipmentDate = v; }

    /**
     * Translates Sterling status codes to plain English.
     * Status codes can have decimals (e.g. 3200.100, 3700.7777).
     * We match on the integer prefix for flexibility.
     */
    /*public String getStatusDescription() {
        if (status == null || status.isBlank()) return "Unknown";

        // Strip decimal suffix for matching (e.g. "3200.100" → "3200")
        String base = status.contains(".") ? status.substring(0, status.indexOf('.')) : status;

        return switch (base.trim()) {
            case "1100" -> "Order Created";
            case "1200" -> "Order Scheduled";
            case "1300" -> "Released to Warehouse";
            case "1400" -> "Awaiting Fulfillment";
            case "2000" -> "Picking in Progress";
            case "2200" -> "Picked";
            case "2300" -> "Packing in Progress";
            case "2500" -> "Packed";
            case "3000" -> "Shipped";
            case "3100" -> "In Transit";
            case "3200.100" -> "Allocated";
            case "3500" -> "Delivery Attempted";
            case "3700" -> "Delivered";
            case "4000" -> "Invoice Created";
            case "9000" -> "Cancelled";
            case "9001" -> "Return Initiated";
            case "9002" -> "Return Received";
            default     -> "In Progress (code: " + status + ")";
        };
    } */

    public String getStatusDescription() {
        if (status == null || status.isBlank()) return "Unknown";
        
        // Use a Map for status descriptions
        return STATUS_DESCRIPTIONS.getOrDefault(status.trim(), getGenericDescription(status));
    }

    private static final Map<String, String> STATUS_DESCRIPTIONS = new ConcurrentHashMap<>();
    static {
        // Order Creation / Sale Statuses
        STATUS_DESCRIPTIONS.put("1100", "Order Created");
        STATUS_DESCRIPTIONS.put("1100.101", "Sale");
        STATUS_DESCRIPTIONS.put("1100.102", "Cancelled");
        STATUS_DESCRIPTIONS.put("1100.700", "Trade In Created");
        STATUS_DESCRIPTIONS.put("1100.701", "TradeIn Initiated");
        STATUS_DESCRIPTIONS.put("1100.702", "Out for Pickup");
        STATUS_DESCRIPTIONS.put("1100.703", "TradeIn Picked");
        
        // Scheduled Statuses
        STATUS_DESCRIPTIONS.put("1200.101", "Sale");
        STATUS_DESCRIPTIONS.put("1200.200", "Account Sale");
        STATUS_DESCRIPTIONS.put("1500", "Scheduled");
        
        // Pick, Pack, Ship Statuses
        STATUS_DESCRIPTIONS.put("2000", "Picking in Progress");
        STATUS_DESCRIPTIONS.put("2200", "Picked");
        STATUS_DESCRIPTIONS.put("2300", "Packing in Progress");
        STATUS_DESCRIPTIONS.put("2500", "Packed");
        STATUS_DESCRIPTIONS.put("3000", "Shipped");
        STATUS_DESCRIPTIONS.put("3100", "In Transit");
        
        // Allocation Status
        STATUS_DESCRIPTIONS.put("3200.100", "Allocated");
        
        // Ready Statuses
        STATUS_DESCRIPTIONS.put("3350.100", "Ready To Pick");
        STATUS_DESCRIPTIONS.put("3350.100.1", "Ready For Customer Pick");
        STATUS_DESCRIPTIONS.put("3350.200", "Ready To Ship");
        STATUS_DESCRIPTIONS.put("3350.300", "Containerized");
        
        // Delivery Statuses
        STATUS_DESCRIPTIONS.put("3500", "Delivery Attempted");
        STATUS_DESCRIPTIONS.put("3700", "Packed");
        STATUS_DESCRIPTIONS.put("3700.01.02", "Return Picked");
        STATUS_DESCRIPTIONS.put("3700.02", "Return Received");
        STATUS_DESCRIPTIONS.put("3700.55", "Item to be Picked");
        STATUS_DESCRIPTIONS.put("3700.70", "Send to Store");
        STATUS_DESCRIPTIONS.put("3700.100", "Connect to Carrier");
        STATUS_DESCRIPTIONS.put("3700.100.01", "Pickup In Progress");
        STATUS_DESCRIPTIONS.put("3700.1001", "Return to Origin");
        STATUS_DESCRIPTIONS.put("3700.1002", "Dropped at DC");
        STATUS_DESCRIPTIONS.put("3700.1003", "Item Received at DC");
        STATUS_DESCRIPTIONS.put("3700.1004", "Received at Store");
        STATUS_DESCRIPTIONS.put("3700.1005", "Send to DC");
        STATUS_DESCRIPTIONS.put("3700.101", "Out for Pickup");
        STATUS_DESCRIPTIONS.put("3700.101.01", "Pickup On Hold");
        STATUS_DESCRIPTIONS.put("3700.102", "Dropped at DC");
        STATUS_DESCRIPTIONS.put("3700.103", "Item Picked");
        STATUS_DESCRIPTIONS.put("3700.103.1", "Item not Picked");
        STATUS_DESCRIPTIONS.put("3700.103.2", "Dropped at Node");
        STATUS_DESCRIPTIONS.put("3700.104", "Pickup on Hold");
        STATUS_DESCRIPTIONS.put("3700.105", "Customer Not Available");
        STATUS_DESCRIPTIONS.put("3700.106", "Contact Customer");
        STATUS_DESCRIPTIONS.put("3700.107", "Dropped at DC");
        STATUS_DESCRIPTIONS.put("3700.108", "Return to Origin");
        STATUS_DESCRIPTIONS.put("3700.109", "Return to be Picked");
        STATUS_DESCRIPTIONS.put("3700.110", "Item Not Picked");
        STATUS_DESCRIPTIONS.put("3700.112", "Dropped at Store");
        STATUS_DESCRIPTIONS.put("3700.113", "Item Received at DC");
        STATUS_DESCRIPTIONS.put("3700.114", "Item Received at Store");
        STATUS_DESCRIPTIONS.put("3700.115", "Send to DC");
        STATUS_DESCRIPTIONS.put("3700.150", "HOTC");
        STATUS_DESCRIPTIONS.put("3700.160", "DIP");
        STATUS_DESCRIPTIONS.put("3700.200", "Out For Delivery");
        STATUS_DESCRIPTIONS.put("3700.300", "Customer Not Available");
        STATUS_DESCRIPTIONS.put("3700.450", "Delivery on hold");
        STATUS_DESCRIPTIONS.put("3700.600", "Contact Customer");
        STATUS_DESCRIPTIONS.put("3700.7777", "Order Delivered");
        STATUS_DESCRIPTIONS.put("3700.800", "Dropped at Store");
        
        // Return Statuses
        STATUS_DESCRIPTIONS.put("3350.100", "Return Initiated");
        STATUS_DESCRIPTIONS.put("3350.200", "Return In Progress");
        STATUS_DESCRIPTIONS.put("3350.300", "Return Picked");
        STATUS_DESCRIPTIONS.put("3900.100", "Item Received at DC");
        STATUS_DESCRIPTIONS.put("3950", "Receipt Closed");
        
        // Invoice Status
        STATUS_DESCRIPTIONS.put("4000", "Invoice Created");
        
        // Cancellation Statuses
        STATUS_DESCRIPTIONS.put("9000", "Cancelled");
        STATUS_DESCRIPTIONS.put("9001", "Return Initiated");
        STATUS_DESCRIPTIONS.put("9002", "Return Received");
    }

    private String getGenericDescription(String status) {
        // Try matching the integer part for generic statuses
        String base = status.contains(".") ? status.substring(0, status.indexOf('.')) : status;
        return switch (base.trim()) {
            case "1100" -> "Order Created";
            case "1200" -> "Order Scheduled";
            case "1300" -> "Released to Warehouse";
            case "1400" -> "Awaiting Fulfillment";
            case "2000" -> "Picking in Progress";
            case "2200" -> "Picked";
            case "2300" -> "Packing in Progress";
            case "2500" -> "Packed";
            case "3000" -> "Shipped";
            case "3100" -> "In Transit";
            case "3200" -> "Allocated";
            case "3350" -> "Ready";
            case "3500" -> "Delivery Attempted";
            case "3700" -> "Delivered";
            case "4000" -> "Invoice Created";
            case "9000" -> "Cancelled";
            case "9001" -> "Return Initiated";
            case "9002" -> "Return Received";
            default -> "In Progress (code: " + status + ")";
        };
    }
}
