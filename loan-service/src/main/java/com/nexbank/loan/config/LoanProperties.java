package com.nexbank.loan.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "loan")
public class LoanProperties {

    private BigDecimal annualInterestPercent = new BigDecimal("12");
    private BigDecimal minAmount = new BigDecimal("10000");
    private BigDecimal maxAmount = new BigDecimal("1000000");
    private int minMonths = 6;
    private int maxMonths = 60;

    public BigDecimal getAnnualInterestPercent() { return annualInterestPercent; }
    public void setAnnualInterestPercent(BigDecimal v) { this.annualInterestPercent = v; }
    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal v) { this.minAmount = v; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal v) { this.maxAmount = v; }
    public int getMinMonths() { return minMonths; }
    public void setMinMonths(int v) { this.minMonths = v; }
    public int getMaxMonths() { return maxMonths; }
    public void setMaxMonths(int v) { this.maxMonths = v; }
}