// agent/OmsTools.java - Updated to remove event publishing
package com.sterling.agent.agent;

import com.sterling.agent.oms.SterlingOmsClient;
import com.sterling.agent.oms.model.*;
import com.sterling.agent.service.InventoryCheckService;
import com.sterling.agent.service.OrderSearchService;
import com.sterling.agent.service.OrderTrackerService;
import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OmsTools {

    private static final Logger log = LoggerFactory.getLogger(OmsTools.class);
    private final SterlingOmsClient sterlingClient;
    private final OrderSearchService orderSearchService;
    private final OrderTrackerService orderTrackerService;

    public OmsTools(SterlingOmsClient sterlingClient, 
                    OrderSearchService orderSearchService,
                    OrderTrackerService orderTrackerService) {
        this.sterlingClient = sterlingClient;
        this.orderSearchService = orderSearchService;
        this.orderTrackerService = orderTrackerService;
    }

    @Tool("""
        Retrieve all product lines in an order by searching across all system layers.
        This will search for existing orders only - never creates orders.
        Use this FIRST when user asks about an order status.
        """)
    public String getOrderLines(String orderNo) {
        log.info("[Tool] getOrderLines → orderNo={}", orderNo);

        // Track the order (no event publishing)
        OrderTrackerService.OrderTrackingInfo trackingInfo = orderTrackerService.trackOrder(orderNo);
        
        // If order found in OMS, return full details
        if (trackingInfo.isFound()) {
            SterlingOrder order = sterlingClient.getFullOrder(orderNo);
            if (order != null) {
                return buildOrderDetailsResponse(order);
            }
        }
        
        // Search across all layers to diagnose where order might be stuck
        OrderSearchService.OrderSearchResult searchResult = orderSearchService.searchOrderAcrossLayers(orderNo);
        
        // If order not found anywhere, provide guidance
        if (searchResult.getOverallStatus() == OrderSearchService.OrderStatus.NOT_FOUND) {
            return buildOrderNotFoundResponse(orderNo, searchResult);
        }
        
        // If system errors, show diagnostic info
        return buildSystemErrorResponse(orderNo, searchResult);
    }
    
    private String buildOrderDetailsResponse(SterlingOrder order) {
        List<SterlingOrderLine> productLines = order.getProductLines();
        
        StringBuilder sb = new StringBuilder();
        sb.append("✅ ORDER FOUND IN SYSTEM\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("Order Number    : ").append(order.getOrderNo()).append("\n");
        sb.append("Order Date      : ").append(fmt(order.getOrderDate())).append("\n");
        sb.append("Order Amount    : INR ").append(fmt(order.getOriginalTotalAmount())).append("\n");
        sb.append("Current Status  : ").append(fmt(order.getStatus())).append("\n");
        sb.append("Payment Status  : ").append(fmt(order.getPaymentStatus())).append("\n");
        sb.append("Hold Status     : ").append("Y".equals(order.getHoldFlag()) ? "⚠️ ON HOLD" : "No holds").append("\n");
        sb.append("\n");
        
        sb.append("📦 ORDER ITEMS (").append(productLines.size()).append(" item")
          .append(productLines.size() > 1 ? "s" : "").append("):\n");
        sb.append("─".repeat(50)).append("\n");
        
        for (SterlingOrderLine line : productLines) {
            sb.append("Line ").append(line.getPrimeLineNo()).append(":\n");
            if (line.getItem() != null) {
                sb.append("  • Item      : ").append(fmt(line.getItem().getItemId())).append("\n");
                sb.append("  • Product   : ").append(fmt(line.getItem().getItemDesc())).append("\n");
            }
            sb.append("  • Status    : ").append(line.getCurrentStatusDescription()).append("\n");
            sb.append("  • Quantity  : ").append(fmt(line.getOrderedQty())).append(" ordered, ")
              .append(fmt(line.getShippedQty())).append(" shipped\n");
            sb.append("\n");
        }
        
        if (productLines.size() > 1) {
            sb.append("─".repeat(50)).append("\n");
            sb.append("💡 This order has ").append(productLines.size()).append(" items. ");
            sb.append("Please tell me which line number you'd like detailed status for.");
        }
        
        return sb.toString();
    }
    
    private String buildOrderNotFoundResponse(String orderNo, OrderSearchService.OrderSearchResult searchResult) {
        StringBuilder sb = new StringBuilder();
        sb.append("❌ ORDER NOT FOUND\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("Order Number: ").append(orderNo).append("\n\n");
        
        sb.append("Search Results across all systems:\n");
        for (OrderSearchService.OrderSearchResult.LayerResult result : searchResult.getLayerResults()) {
            sb.append("  ").append(result.getStatus().getIcon())
              .append(" ").append(result.getLayerName()).append(": ")
              .append(result.getMessage()).append("\n");
        }
        
        sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("🔍 WHAT THIS MEANS:\n");
        sb.append("Since you received an order confirmation but we cannot find it in our systems,\n");
        sb.append("the order may have failed during processing between Hybris → OrderService → OMS.\n\n");
        
        sb.append("📋 WHAT YOU SHOULD DO:\n");
        sb.append("1. Check your email for order confirmation from Croma/Tata Neu\n");
        sb.append("2. Verify payment was deducted from your bank account\n");
        sb.append("3. Wait 5-10 minutes as orders may take time to sync\n");
        sb.append("4. Contact customer support with the order number: ").append(orderNo).append("\n\n");
        
        sb.append("🛒 TO PLACE A NEW ORDER:\n");
        sb.append("Please visit one of our official channels:\n");
        sb.append("  • Croma website: https://www.croma.com\n");
        sb.append("  • Tata Neu App: Download from App Store/Play Store\n");
        sb.append("  • Nearest Croma store: https://www.croma.com/store-locator\n\n");
        
        sb.append("📞 CUSTOMER SUPPORT:\n");
        sb.append("  • Email: care@croma.com\n");
        sb.append("  • Phone: 1800-XXX-XXXX\n");
        sb.append("  • WhatsApp: +91-XXXXXXXXXX\n\n");
        
        sb.append("❓ Would you like me to:\n");
        sb.append("  • Check another order number?\n");
        sb.append("  • Help you find customer support contact?\n");
        sb.append("  • Explain how to track orders once created?\n");
        
        return sb.toString();
    }
    
    private String buildSystemErrorResponse(String orderNo, OrderSearchService.OrderSearchResult searchResult) {
        StringBuilder sb = new StringBuilder();
        sb.append("⚠️ UNABLE TO VERIFY ORDER STATUS\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("Order Number: ").append(orderNo).append("\n\n");
        
        sb.append("System Status:\n");
        for (OrderSearchService.OrderSearchResult.LayerResult result : searchResult.getLayerResults()) {
            if (result.getStatus() == OrderSearchService.OrderSearchResult.LayerStatus.ERROR) {
                sb.append("  ⚠️ ").append(result.getLayerName()).append(": ")
                  .append(result.getMessage()).append("\n");
            }
        }
        
        sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("🔧 NEXT STEPS:\n");
        sb.append("1. Please wait a few minutes and try again\n");
        sb.append("2. Check if you received order confirmation email\n");
        sb.append("3. Contact customer support for assistance\n");
        sb.append("4. Visit https://www.croma.com to check your order status\n");
        
        return sb.toString();
    }
    
    // Keep existing tool methods for line status
    @Tool("Retrieve detailed status for a specific order line")
    public String getOrderLineStatus(String orderNo, int lineNumber) {
        log.info("[Tool] getOrderLineStatus → orderNo={}, lineNumber={}", orderNo, lineNumber);
        
        SterlingOrderLine line = sterlingClient.getOrderLine(orderNo, lineNumber);
        if (line == null) {
            return String.format("Line %d was not found on order %s.", lineNumber, orderNo);
        }
        return buildDetailedLineStatus(orderNo, line);
    }
    
    @Tool("Retrieve detailed status for an order line by item ID")
    public String getLineByItemId(String orderNo, String itemId) {
        log.info("[Tool] getLineByItemId → orderNo={}, itemId={}", orderNo, itemId);
        
        SterlingOrderLine line = sterlingClient.getOrderLineByItemId(orderNo, itemId);
        if (line == null) {
            return "Item '" + itemId + "' was not found on order " + orderNo + ".";
        }
        return buildDetailedLineStatus(orderNo, line);
    }
    
    @Tool("Retrieve order total with tax and charges breakdown")
    public String getOrderTotal(String orderNo) {
        log.info("[Tool] getOrderTotal → orderNo={}", orderNo);
        
        SterlingOrder order = sterlingClient.getFullOrder(orderNo);
        if (order == null) {
            return "Order '" + orderNo + "' not found.";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== Order Amount: ").append(orderNo).append(" ===\n");
        sb.append("Order Date          : ").append(fmt(order.getOrderDate())).append("\n");
        sb.append("Original Amount     : INR ").append(fmt(order.getOriginalTotalAmount())).append("\n");
        
        if (order.getOverallTotals() != null) {
            SterlingTotals t = order.getOverallTotals();
            sb.append("\n--- Breakdown ---\n");
            sb.append("Line Sub Total      : INR ").append(fmt(t.getLineSubTotal())).append("\n");
            sb.append("Tax                 : INR ").append(fmt(t.getGrandTax())).append("\n");
            sb.append("Charges             : INR ").append(fmt(t.getGrandCharges())).append("\n");
            sb.append("Discount            : INR ").append(fmt(t.getGrandDiscount())).append("\n");
            sb.append("Grand Total         : INR ").append(fmt(t.getGrandTotal())).append("\n");
        }
        
        sb.append("\nPayment Status      : ").append(fmt(order.getPaymentStatus())).append("\n");
        return sb.toString();
    }
    
    private String buildDetailedLineStatus(String orderNo, SterlingOrderLine line) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Line ").append(line.getPrimeLineNo())
          .append(" – Order ").append(orderNo).append(" ===\n");
        
        if (line.getItem() != null) {
            sb.append("Item ID           : ").append(fmt(line.getItem().getItemId())).append("\n");
            sb.append("Description       : ").append(fmt(line.getItem().getItemDesc())).append("\n");
        }
        
        sb.append("Qty Ordered       : ").append(fmt(line.getOrderedQty())).append("\n");
        sb.append("Qty Shipped       : ").append(fmt(line.getShippedQty())).append("\n");
        sb.append("Current Status    : ").append(line.getCurrentStatusDescription()).append("\n");
        
        SterlingLineStatus latest = line.getLatestStatus();
        if (latest != null) {
            sb.append("Status Date       : ").append(fmt(latest.getStatusDate())).append("\n");
        }
        
        if (hasValue(line.getReqDeliveryDate())) {
            sb.append("Required Delivery : ").append(fmt(line.getReqDeliveryDate())).append("\n");
        }
        
        return sb.toString();
    }
    
    private String fmt(String v) { return (v == null || v.isBlank()) ? "–" : v; }
    private boolean hasValue(String v) { return v != null && !v.isBlank() && !"0.00".equals(v); }
    
 // agent/OmsTools.java - Add inventory check tool
    @Tool("""
        Check inventory availability for an item based on delivery pincode.
        
        This tool performs a complete inventory check:
        1. First asks for pincode if not provided
        2. Checks sourcing rules for that pincode
        3. Gets commodity code and price for the item
        4. Checks ATP across all DCs in sourcing sequence
        5. Verifies if item is ranged for delivery
        
        Use this when:
        - Customer asks "Is item X available for delivery to pincode Y?"
        - Customer wants to check stock before ordering
        - Customer asks about product availability
        
        Parameters:
        - pincode: Delivery location pincode (6 digits)
        - itemId: The product/item ID to check
        
        Returns: Detailed inventory status with pricing and availability
        """)
    public String checkInventoryAvailability(String pincode, String itemId) {
        log.info("[Tool] checkInventoryAvailability → pincode={}, itemId={}", pincode, itemId);
        
        // Validate pincode
        if (pincode == null || pincode.trim().isEmpty()) {
            return "Please provide a valid 6-digit pincode for delivery location.";
        }
        
        if (!pincode.matches("\\d{6}")) {
            return "Invalid pincode format. Please provide a 6-digit pincode (e.g., 700040).";
        }
        
        if (itemId == null || itemId.trim().isEmpty()) {
            return "Please provide the item ID you want to check.";
        }
        
        // Perform inventory check
        InventoryCheckService.InventoryCheckResult result = 
            InventoryCheckService.checkInventory(pincode, itemId);
        
        return result.getFormattedResponse();
    }

    // Helper tool to get pincode from user if not provided
    @Tool("""
        Ask user for delivery pincode to check inventory availability.
        Use this when customer asks about product availability but hasn't provided pincode.
        """)
    public String askForPincode(String itemId) {
        return String.format(
            "To check availability for item %s, please provide your delivery pincode (6 digits).\n" +
            "Example: 700040, 400001, 110001",
            itemId
        );
    }
}