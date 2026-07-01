package com.sterling.agent.oms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Reusable totals block.
 * Used by OverallTotals, InvoicedTotals, and RemainingTotals in the Sterling response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SterlingTotals {

    @JsonProperty("GrandTotal")   private String grandTotal;
    @JsonProperty("LineSubTotal") private String lineSubTotal;
    @JsonProperty("GrandTax")     private String grandTax;
    @JsonProperty("GrandCharges") private String grandCharges;
    @JsonProperty("GrandDiscount")private String grandDiscount;
    @JsonProperty("HdrTotal")     private String hdrTotal;
    @JsonProperty("HdrTax")       private String hdrTax;
    @JsonProperty("HdrCharges")   private String hdrCharges;
    @JsonProperty("HdrDiscount")  private String hdrDiscount;

    public String getGrandTotal()    { return grandTotal; }
    public void   setGrandTotal(String v)    { this.grandTotal = v; }

    public String getLineSubTotal()  { return lineSubTotal; }
    public void   setLineSubTotal(String v)  { this.lineSubTotal = v; }

    public String getGrandTax()      { return grandTax; }
    public void   setGrandTax(String v)      { this.grandTax = v; }

    public String getGrandCharges()  { return grandCharges; }
    public void   setGrandCharges(String v)  { this.grandCharges = v; }

    public String getGrandDiscount() { return grandDiscount; }
    public void   setGrandDiscount(String v) { this.grandDiscount = v; }

    public String getHdrTotal()      { return hdrTotal; }
    public void   setHdrTotal(String v)      { this.hdrTotal = v; }

    public String getHdrTax()        { return hdrTax; }
    public void   setHdrTax(String v)        { this.hdrTax = v; }

    public String getHdrCharges()    { return hdrCharges; }
    public void   setHdrCharges(String v)    { this.hdrCharges = v; }

    public String getHdrDiscount()   { return hdrDiscount; }
    public void   setHdrDiscount(String v)   { this.hdrDiscount = v; }
}
