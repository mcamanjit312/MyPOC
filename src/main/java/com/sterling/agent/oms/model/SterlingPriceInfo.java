package com.sterling.agent.oms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SterlingPriceInfo {

    @JsonProperty("Currency")               private String currency;
    @JsonProperty("EnterpriseCurrency")     private String enterpriseCurrency;
    @JsonProperty("TotalAmount")            private String totalAmount;
    @JsonProperty("ReportingConversionRate")private String reportingConversionRate;
    @JsonProperty("ReportingConversionDate")private String reportingConversionDate;

    public String getCurrency()                  { return currency; }
    public void   setCurrency(String v)                  { this.currency = v; }

    public String getEnterpriseCurrency()        { return enterpriseCurrency; }
    public void   setEnterpriseCurrency(String v)        { this.enterpriseCurrency = v; }

    public String getTotalAmount()               { return totalAmount; }
    public void   setTotalAmount(String v)               { this.totalAmount = v; }

    public String getReportingConversionRate()   { return reportingConversionRate; }
    public void   setReportingConversionRate(String v)   { this.reportingConversionRate = v; }

    public String getReportingConversionDate()   { return reportingConversionDate; }
    public void   setReportingConversionDate(String v)   { this.reportingConversionDate = v; }
}
