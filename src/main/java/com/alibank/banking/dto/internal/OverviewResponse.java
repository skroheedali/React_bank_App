package com.alibank.banking.dto.internal;

import java.math.BigDecimal;
import java.util.List;

public class OverviewResponse {

    private long totalCustomers;
    private BigDecimal totalBankBalance;
    private long dailyTransactions;
    private long activeLoans;
    private long fraudAlerts;
    private BigDecimal dailyRevenue;
    private List<MonthlyTransactionPoint> monthlyTransactions;

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public BigDecimal getTotalBankBalance() {
        return totalBankBalance;
    }

    public void setTotalBankBalance(BigDecimal totalBankBalance) {
        this.totalBankBalance = totalBankBalance;
    }

    public long getDailyTransactions() {
        return dailyTransactions;
    }

    public void setDailyTransactions(long dailyTransactions) {
        this.dailyTransactions = dailyTransactions;
    }

    public long getActiveLoans() {
        return activeLoans;
    }

    public void setActiveLoans(long activeLoans) {
        this.activeLoans = activeLoans;
    }

    public long getFraudAlerts() {
        return fraudAlerts;
    }

    public void setFraudAlerts(long fraudAlerts) {
        this.fraudAlerts = fraudAlerts;
    }

    public BigDecimal getDailyRevenue() {
        return dailyRevenue;
    }

    public void setDailyRevenue(BigDecimal dailyRevenue) {
        this.dailyRevenue = dailyRevenue;
    }

    public List<MonthlyTransactionPoint> getMonthlyTransactions() {
        return monthlyTransactions;
    }

    public void setMonthlyTransactions(List<MonthlyTransactionPoint> monthlyTransactions) {
        this.monthlyTransactions = monthlyTransactions;
    }
}
