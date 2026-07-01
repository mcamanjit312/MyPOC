// service/InventoryCheckService.java - Updated methods to handle missing data
package com.sterling.agent.service;

import com.sterling.agent.util.SchemaResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class InventoryCheckService {
    
    private static final Logger log = LoggerFactory.getLogger(InventoryCheckService.class);
    
    private static JdbcTemplate jdbcTemplate = new JdbcTemplate();
    private static SchemaResolver schemaResolver = null;
    
    public InventoryCheckService(
            @Qualifier("sterlingJdbcTemplate") JdbcTemplate jdbcTemplate,
            SchemaResolver schemaResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.schemaResolver = schemaResolver;
        log.info("InventoryCheckService initialized with schema: {}", schemaResolver.getSchemaName());
    }
    
    private static String qualifyTable(String tableName) {
        return schemaResolver.qualifyTableName(tableName);
    }
    
    /**
     * Complete inventory check flow
     */
    public static InventoryCheckResult checkInventory(String pincode, String itemId) {
        log.info("Checking inventory for pincode={}, itemId={}", pincode, itemId);
        
        InventoryCheckResult result = new InventoryCheckResult();
        result.setPincode(pincode);
        result.setItemId(itemId);
        
        try {
            // Test database connection first
            testDatabaseConnection();
            
            // Step 1: Get commodity code and price for the item
            ItemDetails itemDetails = getItemDetails(itemId);
            if (itemDetails == null) {
                result.setSuccess(false);
                result.setMessage("❌ Item " + itemId + " not found in catalog. Please check the item ID and try again.");
                return result;
            }
            result.setCommodityCode(itemDetails.getCommodityCode());
            result.setUnitPrice(itemDetails.getUnitPrice());
            
            // Step 2: Get sourcing rule for pincode and commodity
            SourcingRule sourcingRule = getSourcingRule(pincode, itemDetails.getCommodityCode());
            if (sourcingRule == null || sourcingRule.getDcList().isEmpty()) {
                result.setSuccess(false);
                result.setAvailable(false);
                result.setMessage(buildNoSourcingRuleMessage(pincode, itemId, itemDetails));
                return result;
            }
            result.setSourcingSequence(sourcingRule.getSequence());
            
            // Step 3: Check ATP across all DCs in sequence
            List<InventoryAvailability> availabilityList = new ArrayList<>();
            boolean found = false;
            
            for (String dc : sourcingRule.getDcList()) {
                InventoryAvailability availability = checkATP(itemId, dc);
                availabilityList.add(availability);
                
                if (availability.getAtp() > 0 && availability.isRanged()) {
                    result.setAvailable(true);
                    result.setAvailableDc(dc);
                    result.setAtpQuantity(availability.getAtp());
                    result.setRanged(availability.isRanged());
                    result.setMessage(String.format(
                        "✅ Item %s is IN STOCK at %s with %d units available at ₹%.2f each\n" +
                        "💡 Total order value: ₹%.2f",
                        itemId, getDcDisplayName(dc), availability.getAtp(), 
                        itemDetails.getUnitPrice(),
                        itemDetails.getUnitPrice().multiply(BigDecimal.valueOf(availability.getAtp()))
                    ));
                    found = true;
                    break;
                }
            }
            result.setAvailabilityList(availabilityList);
            
            if (!found) {
                result.setAvailable(false);
                result.setMessage(buildOutOfStockMessage(pincode, itemId, itemDetails, availabilityList));
            }
            
        } catch (Exception e) {
            log.error("Error checking inventory: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("❌ System error while checking inventory: " + e.getMessage() + 
                            "\nPlease try again later or contact customer support.");
        }
        
        return result;
    }
    
    private static String buildNoSourcingRuleMessage(String pincode, String itemId, ItemDetails itemDetails) {
        StringBuilder sb = new StringBuilder();
        sb.append("📍 ITEM AVAILABILITY CHECK\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("Item ID        : ").append(itemId).append("\n");
        sb.append("Commodity Code : ").append(itemDetails.getCommodityCode()).append("\n");
        sb.append("Unit Price     : ₹").append(itemDetails.getUnitPrice()).append("\n");
        sb.append("Pincode        : ").append(pincode).append("\n\n");
        
        sb.append("⚠️ DELIVERY NOT AVAILABLE\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("This item cannot be delivered to pincode ").append(pincode).append(".\n\n");
        
        sb.append("💡 ALTERNATIVES:\n");
        sb.append("1. Check availability at other pincodes\n");
        sb.append("2. Visit your nearest Croma store for in-store pickup\n");
        sb.append("3. Check similar items that might be available for delivery\n");
        sb.append("4. Contact customer support for assistance\n\n");
        
        sb.append("📞 Customer Support:\n");
        sb.append("   • Phone: 1800-XXX-XXXX\n");
        sb.append("   • Email: care@croma.com\n");
        sb.append("   • Website: https://www.croma.com/support\n");
        
        return sb.toString();
    }
    
    private static String buildOutOfStockMessage(String pincode, String itemId, ItemDetails itemDetails, 
                                          List<InventoryAvailability> availabilityList) {
        StringBuilder sb = new StringBuilder();
        sb.append("📍 ITEM AVAILABILITY CHECK\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("Item ID        : ").append(itemId).append("\n");
        sb.append("Commodity Code : ").append(itemDetails.getCommodityCode()).append("\n");
        sb.append("Unit Price     : ₹").append(itemDetails.getUnitPrice()).append("\n");
        sb.append("Pincode        : ").append(pincode).append("\n\n");
        
        sb.append("❌ OUT OF STOCK\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("This item is currently out of stock for delivery to pincode ").append(pincode).append(".\n\n");
        
        // Show availability across DCs if any stock exists but not ranged
        boolean hasStockButNotRanged = availabilityList.stream()
            .anyMatch(a -> a.getAtp() > 0 && !a.isRanged());
        
        if (hasStockButNotRanged) {
            sb.append("📦 Stock Availability (Not Ranged for Delivery):\n");
            for (InventoryAvailability inv : availabilityList) {
                if (inv.getAtp() > 0) {
                    sb.append("   • ").append(inv.getDcCode()).append(": ")
                      .append(inv.getAtp()).append(" units available (Store Pickup Only)\n");
                }
            }
            sb.append("\n💡 You may purchase this item at your nearest Croma store.\n");
        } else {
            sb.append("📦 No stock available in any fulfillment center.\n\n");
            sb.append("💡 SUGGESTIONS:\n");
            sb.append("1. Check again later as stock may be replenished\n");
            sb.append("2. Visit a Croma store for in-store availability\n");
            sb.append("3. Check similar alternative products\n");
        }
        
        sb.append("\n📞 Need help? Contact customer support: 1800-XXX-XXXX\n");
        
        return sb.toString();
    }
    
    private static String getDcDisplayName(String dcCode) {
        // Map DC codes to user-friendly names
        Map<String, String> dcNames = new HashMap<>();
        dcNames.put("A001", "Mumbai DC");
        dcNames.put("B002", "Delhi DC");
        dcNames.put("C003", "Bangalore DC");
        dcNames.put("D004", "Kolkata DC");
        dcNames.put("E005", "Chennai DC");
        dcNames.put("F006", "Hyderabad DC");
        dcNames.put("G007", "Pune DC");
        dcNames.put("H008", "Ahmedabad DC");
        // Add more mappings as needed
        
        return dcNames.getOrDefault(dcCode, dcCode);
    }
    
    private static void testDatabaseConnection() {
        try {
            String testQuery = "SELECT 'Connected' FROM " + qualifyTable("SYSIBM.SYSDUMMY1");
            String result = jdbcTemplate.queryForObject(testQuery, String.class);
            log.info("Database connection test: {}", result);
        } catch (Exception e) {
            log.error("Database connection test failed: {}", e.getMessage());
            throw new RuntimeException("Cannot connect to database: " + e.getMessage());
        }
    }
    
    private static ItemDetails getItemDetails(String itemId) {
        String tableName = qualifyTable("yfs_item");
        String sql = "SELECT Item_id, commodity_code, Unit_cost FROM " + tableName + " WHERE item_id = ?";
        
        log.debug("Executing SQL: {}", sql);
        
        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{itemId}, (rs, rowNum) -> {
                ItemDetails details = new ItemDetails();
                details.setItemId(rs.getString("Item_id"));
                details.setCommodityCode(rs.getString("commodity_code"));
                details.setUnitPrice(rs.getBigDecimal("Unit_cost"));
                return details;
            });
        } catch (EmptyResultDataAccessException e) {
            log.warn("Item not found: {}", itemId);
            return null;
        } catch (Exception e) {
            log.error("Error fetching item details for {}: {}", itemId, e.getMessage());
            return null;
        }
    }
    
    private static SourcingRule getSourcingRule(String pincode, String commodityCode) {
        String hdrTable = qualifyTable("yfs_sourcing_rule_hdr");
        String dtlTable = qualifyTable("yfs_sourcing_rule_dtl");
        
        String sql = 
            "SELECT " +
            "  h.REGION_KEY, " +
            "  h.ITEM_CLASSIFICATION3, " +
            "  h.FULFILLMENT_TYPE, " +
            "  h.ORDER_SOURCING_CLASSIFICATION, " +
            "  LISTAGG(TRIM(d.SEQ_NO)|| ':' || TRIM(d.FROM_NODE_KEY), ',') WITHIN GROUP (ORDER BY d.SEQ_NO ASC) AS SEQUENCE " +
            "FROM " + hdrTable + " h " +
            "JOIN " + dtlTable + " d ON h.SOURCING_RULE_HDR_KEY = d.SOURCING_RULE_HDR_KEY " +
            "WHERE h.fulfillment_type IN ('HDEL') " +
            "  AND h.region_key = ? " +
            "  AND (h.ITEM_CLASSIFICATION3 = ? OR h.ITEM_CLASSIFICATION3 = 'ALL') " +
            "GROUP BY h.REGION_KEY, h.ITEM_CLASSIFICATION3, h.FULFILLMENT_TYPE, h.ORDER_SOURCING_CLASSIFICATION";
        
        log.debug("Executing sourcing rule query for pincode={}, commodity={}", pincode, commodityCode);
        
        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{pincode, commodityCode}, (rs, rowNum) -> {
                SourcingRule rule = new SourcingRule();
                rule.setPincode(rs.getString("REGION_KEY"));
                rule.setCommodityCode(rs.getString("ITEM_CLASSIFICATION3"));
                rule.setFulfillmentType(rs.getString("FULFILLMENT_TYPE"));
                rule.setSourcingClassification(rs.getString("ORDER_SOURCING_CLASSIFICATION"));
                rule.setSequence(rs.getString("SEQUENCE"));
                
                // Parse sequence to extract DC list in order
                List<String> dcList = new ArrayList<>();
                String sequence = rs.getString("SEQUENCE");
                if (sequence != null && !sequence.isEmpty()) {
                    String[] parts = sequence.split(",");
                    for (String part : parts) {
                        String[] seqParts = part.split(":");
                        if (seqParts.length == 2) {
                            dcList.add(seqParts[1].trim());
                        }
                    }
                }
                rule.setDcList(dcList);
                return rule;
            });
        } catch (EmptyResultDataAccessException e) {
            log.warn("No sourcing rule found for pincode={}, commodity={}", pincode, commodityCode);
            return null;
        } catch (Exception e) {
            log.error("Error fetching sourcing rule: {}", e.getMessage());
            return null;
        }
    }
    
    private static InventoryAvailability checkATP(String itemId, String shipNodeKey) {
        String itemTable = qualifyTable("YFS_INVENTORY_ITEM");
        String supplyTable = qualifyTable("YFS_INVENTORY_SUPPLY");
        String reservationTable = qualifyTable("YFS_INVENTORY_RESERVATION");
        String demandTable = qualifyTable("YFS_INVENTORY_DEMAND");
        String alertsTable = qualifyTable("YFS_INVENTORY_ALERTS");
        String shipNodeTable = qualifyTable("YFS_ITEM_SHIP_NODE");
        String rangeTable = qualifyTable("EXTN_CHANNEL_RANGE");
        
        String sql = 
            "SELECT " +
            "  trim(i.ITEM_ID) AS ITEM_ID, " +
            "  ? AS SHIPNODE_KEY, " +
            "  COALESCE(SUM(s.QUANTITY), 0) AS SUPPLY_QTY, " +
            "  COALESCE(SUM(r.QUANTITY), 0) AS RESERVATION_QTY, " +
            "  COALESCE(SUM(d.QUANTITY), 0) AS DEMAND_QTY, " +
            "  COALESCE(a.TOTAL_ONHAND_AVAILABLE_QTY, 0) AS ATP, " +
            "  cr.RANGE_FLAG " +
            "FROM " + itemTable + " i " +
            "LEFT JOIN " + supplyTable + " s ON i.INVENTORY_ITEM_KEY = s.INVENTORY_ITEM_KEY AND s.SHIPNODE_KEY = ? AND s.SUPPLY_TYPE = 'ONHAND' " +
            "LEFT JOIN " + reservationTable + " r ON i.INVENTORY_ITEM_KEY = r.INVENTORY_ITEM_KEY AND r.SHIPNODE_KEY = ? " +
            "LEFT JOIN " + demandTable + " d ON i.INVENTORY_ITEM_KEY = d.INVENTORY_ITEM_KEY AND d.SHIPNODE_KEY = ? AND d.QUANTITY <> 0 " +
            "LEFT JOIN ( " +
            "  SELECT a.INVENTORY_ITEM_KEY, n.SHIPNODE_KEY, SUM(a.ONHAND_AVAILABLE_QUANTITY) AS TOTAL_ONHAND_AVAILABLE_QTY " +
            "  FROM " + alertsTable + " a " +
            "  JOIN " + shipNodeTable + " n ON a.DISTRIBUTION_RULE_ID = n.DISTRIBUTION_RULE_ID " +
            "  WHERE a.DISTRIBUTION_RULE_ID LIKE 'EC%' " +
            "  GROUP BY a.INVENTORY_ITEM_KEY, n.SHIPNODE_KEY " +
            ") a ON i.INVENTORY_ITEM_KEY = a.INVENTORY_ITEM_KEY AND a.SHIPNODE_KEY = ? " +
            "LEFT JOIN " + rangeTable + " cr ON i.ITEM_ID = cr.ITEM_ID " +
            "WHERE i.ITEM_ID = ? " +
            "GROUP BY i.ITEM_ID, a.TOTAL_ONHAND_AVAILABLE_QTY, cr.RANGE_FLAG";
        
        log.debug("Executing ATP check for item={}, dc={}", itemId, shipNodeKey);
        
        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{shipNodeKey, shipNodeKey, shipNodeKey, shipNodeKey, shipNodeKey, itemId}, (rs, rowNum) -> {
                InventoryAvailability availability = new InventoryAvailability();
                availability.setItemId(rs.getString("ITEM_ID"));
                availability.setDcCode(rs.getString("SHIPNODE_KEY"));
                availability.setSupplyQty(rs.getInt("SUPPLY_QTY"));
                availability.setReservationQty(rs.getInt("RESERVATION_QTY"));
                availability.setDemandQty(rs.getInt("DEMAND_QTY"));
                availability.setAtp(rs.getInt("ATP"));
                availability.setRanged("Y".equalsIgnoreCase(rs.getString("RANGE_FLAG")));
                return availability;
            });
        } catch (EmptyResultDataAccessException e) {
            log.warn("No ATP data found for item={}, dc={}", itemId, shipNodeKey);
            InventoryAvailability availability = new InventoryAvailability();
            availability.setItemId(itemId);
            availability.setDcCode(shipNodeKey);
            availability.setAtp(0);
            availability.setRanged(false);
            return availability;
        } catch (Exception e) {
            log.error("ATP check failed for item={}, dc={}: {}", itemId, shipNodeKey, e.getMessage());
            InventoryAvailability availability = new InventoryAvailability();
            availability.setItemId(itemId);
            availability.setDcCode(shipNodeKey);
            availability.setAtp(0);
            availability.setRanged(false);
            return availability;
        }
    }
    
    // Inner classes remain the same
    public static class InventoryCheckResult {
        private boolean success = true;
        private String pincode;
        private String itemId;
        private String commodityCode;
        private BigDecimal unitPrice;
        private String sourcingSequence;
        private boolean available;
        private String availableDc;
        private int atpQuantity;
        private boolean ranged;
        private String message;
        private List<InventoryAvailability> availabilityList = new ArrayList<>();
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }
        public String getItemId() { return itemId; }
        public void setItemId(String itemId) { this.itemId = itemId; }
        public String getCommodityCode() { return commodityCode; }
        public void setCommodityCode(String commodityCode) { this.commodityCode = commodityCode; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public String getSourcingSequence() { return sourcingSequence; }
        public void setSourcingSequence(String sourcingSequence) { this.sourcingSequence = sourcingSequence; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        public String getAvailableDc() { return availableDc; }
        public void setAvailableDc(String availableDc) { this.availableDc = availableDc; }
        public int getAtpQuantity() { return atpQuantity; }
        public void setAtpQuantity(int atpQuantity) { this.atpQuantity = atpQuantity; }
        public boolean isRanged() { return ranged; }
        public void setRanged(boolean ranged) { this.ranged = ranged; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public List<InventoryAvailability> getAvailabilityList() { return availabilityList; }
        public void setAvailabilityList(List<InventoryAvailability> availabilityList) { this.availabilityList = availabilityList; }
        
        public String getFormattedResponse() {
            return message;
        }
    }
    
    public static class ItemDetails {
        private String itemId;
        private String commodityCode;
        private BigDecimal unitPrice;
        
        public String getItemId() { return itemId; }
        public void setItemId(String itemId) { this.itemId = itemId; }
        public String getCommodityCode() { return commodityCode; }
        public void setCommodityCode(String commodityCode) { this.commodityCode = commodityCode; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    }
    
    public static class SourcingRule {
        private String pincode;
        private String commodityCode;
        private String fulfillmentType;
        private String sourcingClassification;
        private String sequence;
        private List<String> dcList = new ArrayList<>();
        
        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }
        public String getCommodityCode() { return commodityCode; }
        public void setCommodityCode(String commodityCode) { this.commodityCode = commodityCode; }
        public String getFulfillmentType() { return fulfillmentType; }
        public void setFulfillmentType(String fulfillmentType) { this.fulfillmentType = fulfillmentType; }
        public String getSourcingClassification() { return sourcingClassification; }
        public void setSourcingClassification(String sourcingClassification) { this.sourcingClassification = sourcingClassification; }
        public String getSequence() { return sequence; }
        public void setSequence(String sequence) { this.sequence = sequence; }
        public List<String> getDcList() { return dcList; }
        public void setDcList(List<String> dcList) { this.dcList = dcList; }
    }
    
    public static class InventoryAvailability {
        private String itemId;
        private String dcCode;
        private int supplyQty;
        private int reservationQty;
        private int demandQty;
        private int atp;
        private boolean ranged;
        
        public String getItemId() { return itemId; }
        public void setItemId(String itemId) { this.itemId = itemId; }
        public String getDcCode() { return dcCode; }
        public void setDcCode(String dcCode) { this.dcCode = dcCode; }
        public int getSupplyQty() { return supplyQty; }
        public void setSupplyQty(int supplyQty) { this.supplyQty = supplyQty; }
        public int getReservationQty() { return reservationQty; }
        public void setReservationQty(int reservationQty) { this.reservationQty = reservationQty; }
        public int getDemandQty() { return demandQty; }
        public void setDemandQty(int demandQty) { this.demandQty = demandQty; }
        public int getAtp() { return atp; }
        public void setAtp(int atp) { this.atp = atp; }
        public boolean isRanged() { return ranged; }
        public void setRanged(boolean ranged) { this.ranged = ranged; }
    }
}