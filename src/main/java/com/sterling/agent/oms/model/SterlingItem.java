package com.sterling.agent.oms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Item details nested inside each OrderLine from getOrderList response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SterlingItem {

    @JsonProperty("ItemID")        private String itemId;
    @JsonProperty("ItemDesc")      private String itemDesc;
    @JsonProperty("ItemShortDesc") private String itemShortDesc;
    @JsonProperty("UnitOfMeasure") private String unitOfMeasure;
    @JsonProperty("ItemWeight")    private String itemWeight;
    @JsonProperty("ItemWeightUOM") private String itemWeightUOM;
    @JsonProperty("ProductLine")   private String productLine;

    public String getItemId()        { return itemId; }
    public void   setItemId(String v)        { this.itemId = v; }

    public String getItemDesc()      { return itemDesc; }
    public void   setItemDesc(String v)      { this.itemDesc = v; }

    public String getItemShortDesc() { return itemShortDesc; }
    public void   setItemShortDesc(String v) { this.itemShortDesc = v; }

    public String getUnitOfMeasure() { return unitOfMeasure; }
    public void   setUnitOfMeasure(String v) { this.unitOfMeasure = v; }

    public String getItemWeight()    { return itemWeight; }
    public void   setItemWeight(String v)    { this.itemWeight = v; }

    public String getItemWeightUOM() { return itemWeightUOM; }
    public void   setItemWeightUOM(String v) { this.itemWeightUOM = v; }

    public String getProductLine()   { return productLine; }
    public void   setProductLine(String v)   { this.productLine = v; }
}
