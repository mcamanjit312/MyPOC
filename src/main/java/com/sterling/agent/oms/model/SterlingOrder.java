package com.sterling.agent.oms.model;

import java.util.List;

/**
 * Represents a single Order parsed from CromaGetOrderList_AI XML response.
 * Uses plain Java — no Jackson/JAXB annotations needed (parsed via DOM).
 */
public class SterlingOrder {

    private String orderNo;
    private String orderHeaderKey;
    private String orderDate;
    private String orderType;
    private String documentType;
    private String enterpriseCode;
    private String sellerOrganizationCode;
    private String status;
    private String minOrderStatusDesc;
    private String maxOrderStatusDesc;
    private String paymentStatus;
    private String holdFlag;
    private String holdReasonCode;
    private String entryType;
    private String originalTotalAmount;
    private String sourcingClassification;
    private SterlingTotals overallTotals;
    private SterlingPriceInfo priceInfo;

    // All order lines — parsed from OrderLine elements
    private List<SterlingOrderLine> orderLines;

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getOrderNo()                  { return orderNo; }
    public void   setOrderNo(String v)                  { this.orderNo = v; }

    public String getOrderHeaderKey()           { return orderHeaderKey; }
    public void   setOrderHeaderKey(String v)           { this.orderHeaderKey = v; }

    public String getOrderDate()                { return orderDate; }
    public void   setOrderDate(String v)                { this.orderDate = v; }

    public String getOrderType()                { return orderType; }
    public void   setOrderType(String v)                { this.orderType = v; }

    public String getDocumentType()             { return documentType; }
    public void   setDocumentType(String v)             { this.documentType = v; }

    public String getEnterpriseCode()           { return enterpriseCode; }
    public void   setEnterpriseCode(String v)           { this.enterpriseCode = v; }

    public String getSellerOrganizationCode()   { return sellerOrganizationCode; }
    public void   setSellerOrganizationCode(String v)   { this.sellerOrganizationCode = v; }

    public String getStatus()                   { return status; }
    public void   setStatus(String v)                   { this.status = v; }

    public String getMinOrderStatusDesc()       { return minOrderStatusDesc; }
    public void   setMinOrderStatusDesc(String v)       { this.minOrderStatusDesc = v; }

    public String getMaxOrderStatusDesc()       { return maxOrderStatusDesc; }
    public void   setMaxOrderStatusDesc(String v)       { this.maxOrderStatusDesc = v; }

    public String getPaymentStatus()            { return paymentStatus; }
    public void   setPaymentStatus(String v)            { this.paymentStatus = v; }

    public String getHoldFlag()                 { return holdFlag; }
    public void   setHoldFlag(String v)                 { this.holdFlag = v; }

    public String getHoldReasonCode()           { return holdReasonCode; }
    public void   setHoldReasonCode(String v)           { this.holdReasonCode = v; }

    public String getEntryType()                { return entryType; }
    public void   setEntryType(String v)                { this.entryType = v; }

    public String getOriginalTotalAmount()      { return originalTotalAmount; }
    public void   setOriginalTotalAmount(String v)      { this.originalTotalAmount = v; }

    public String getSourcingClassification()   { return sourcingClassification; }
    public void   setSourcingClassification(String v)   { this.sourcingClassification = v; }

    public SterlingTotals getOverallTotals()    { return overallTotals; }
    public void setOverallTotals(SterlingTotals v)      { this.overallTotals = v; }

    public SterlingPriceInfo getPriceInfo()     { return priceInfo; }
    public void setPriceInfo(SterlingPriceInfo v)       { this.priceInfo = v; }

    public List<SterlingOrderLine> getOrderLines()          { return orderLines; }
    public void setOrderLines(List<SterlingOrderLine> v)    { this.orderLines = v; }

    /** Returns only PROD lines (excludes HomeDelivery service lines) */
    public List<SterlingOrderLine> getProductLines() {
        if (orderLines == null) return List.of();
        return orderLines.stream()
                .filter(l -> "PROD".equals(l.getItemGroupCode()))
                .toList();
    }
}
