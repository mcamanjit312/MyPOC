package com.sterling.agent.oms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Root object returned by:
 *   POST /smcfs/restapi/invoke/getOrderList
 *   body: <Order OrderNo="EC264937405440"/>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SterlingOrderListResponse {

    @JsonProperty("Order")              private List<SterlingOrder> orders;
    @JsonProperty("TotalOrderList")     private String totalOrderList;
    @JsonProperty("LastRecordSet")      private String lastRecordSet;
    @JsonProperty("LastOrderHeaderKey") private String lastOrderHeaderKey;
    @JsonProperty("ReadFromHistory")    private String readFromHistory;

    public List<SterlingOrder> getOrders()          { return orders; }
    public void setOrders(List<SterlingOrder> v)    { this.orders = v; }

    public String getTotalOrderList()               { return totalOrderList; }
    public void setTotalOrderList(String v)         { this.totalOrderList = v; }

    public String getLastRecordSet()                { return lastRecordSet; }
    public void setLastRecordSet(String v)          { this.lastRecordSet = v; }

    public String getLastOrderHeaderKey()           { return lastOrderHeaderKey; }
    public void setLastOrderHeaderKey(String v)     { this.lastOrderHeaderKey = v; }

    public String getReadFromHistory()              { return readFromHistory; }
    public void setReadFromHistory(String v)        { this.readFromHistory = v; }
}
