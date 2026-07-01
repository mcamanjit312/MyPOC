package com.sterling.agent.oms.model;

import java.util.List;

/**
 * A single order line parsed from XML. Includes Item and all OrderStatus entries.
 */
public class SterlingOrderLine {

    private String primeLineNo;
    private String subLineNo;
    private String orderLineKey;
    private String orderedQty;
    private String shippedQty;
    private String fillQuantity;
    private String unitOfMeasure;
    private String deliveryMethod;
    private String fulfillmentType;
    private String reqDeliveryDate;
    private String earliestDeliveryDate;
    private String carrierServiceCode;
    private String scac;
    private String shipNode;
    private String holdFlag;
    private String itemGroupCode;
    private SterlingItem item;
    private List<SterlingLineStatus> allStatuses;

    // ── Convenience ───────────────────────────────────────────────────────────

    /** Returns the latest (last) status entry. */
    public SterlingLineStatus getLatestStatus() {
        if (allStatuses == null || allStatuses.isEmpty()) return null;
        return allStatuses.get(allStatuses.size() - 1);
    }

    /** Human-readable status from the latest OrderStatus code. */
    public String getCurrentStatusDescription() {
        SterlingLineStatus latest = getLatestStatus();
        if (latest == null) return "Unknown";
        return latest.getStatusDescription();
    }

    /** True if this is a product line (not a service line like HomeDelivery). */
    public boolean isProductLine() {
        return "PROD".equals(itemGroupCode);
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public String getPrimeLineNo()          { return primeLineNo; }
    public void   setPrimeLineNo(String v)          { this.primeLineNo = v; }

    public String getSubLineNo()            { return subLineNo; }
    public void   setSubLineNo(String v)            { this.subLineNo = v; }

    public String getOrderLineKey()         { return orderLineKey; }
    public void   setOrderLineKey(String v)         { this.orderLineKey = v; }

    public String getOrderedQty()           { return orderedQty; }
    public void   setOrderedQty(String v)           { this.orderedQty = v; }

    public String getShippedQty()           { return shippedQty; }
    public void   setShippedQty(String v)           { this.shippedQty = v; }

    public String getFillQuantity()         { return fillQuantity; }
    public void   setFillQuantity(String v)         { this.fillQuantity = v; }

    public String getUnitOfMeasure()        { return unitOfMeasure; }
    public void   setUnitOfMeasure(String v)        { this.unitOfMeasure = v; }

    public String getDeliveryMethod()       { return deliveryMethod; }
    public void   setDeliveryMethod(String v)       { this.deliveryMethod = v; }

    public String getFulfillmentType()      { return fulfillmentType; }
    public void   setFulfillmentType(String v)      { this.fulfillmentType = v; }

    public String getReqDeliveryDate()      { return reqDeliveryDate; }
    public void   setReqDeliveryDate(String v)      { this.reqDeliveryDate = v; }

    public String getEarliestDeliveryDate() { return earliestDeliveryDate; }
    public void   setEarliestDeliveryDate(String v) { this.earliestDeliveryDate = v; }

    public String getCarrierServiceCode()   { return carrierServiceCode; }
    public void   setCarrierServiceCode(String v)   { this.carrierServiceCode = v; }

    public String getScac()                 { return scac; }
    public void   setScac(String v)                 { this.scac = v; }

    public String getShipNode()             { return shipNode; }
    public void   setShipNode(String v)             { this.shipNode = v; }

    public String getHoldFlag()             { return holdFlag; }
    public void   setHoldFlag(String v)             { this.holdFlag = v; }

    public String getItemGroupCode()        { return itemGroupCode; }
    public void   setItemGroupCode(String v)        { this.itemGroupCode = v; }

    public SterlingItem getItem()                   { return item; }
    public void setItem(SterlingItem v)             { this.item = v; }

    public List<SterlingLineStatus> getAllStatuses()         { return allStatuses; }
    public void setAllStatuses(List<SterlingLineStatus> v)  { this.allStatuses = v; }
}
