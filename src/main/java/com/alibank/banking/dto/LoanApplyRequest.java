package com.alibank.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class LoanApplyRequest {

    @NotBlank(message = "Loan type is required")
    private String loanType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1000.00", message = "Minimum loan amount is 1000")
    private BigDecimal amount;

    @NotNull(message = "Loan duration is required")
    private Integer loanDurationMonths;

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotNull(message = "Income is required")
    @DecimalMin(value = "0.00", message = "Income must be 0 or greater")
    private BigDecimal income;

    @NotBlank(message = "Purpose is required")
    private String purpose;

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getLoanDurationMonths() {
        return loanDurationMonths;
    }

    public void setLoanDurationMonths(Integer loanDurationMonths) {
        this.loanDurationMonths = loanDurationMonths;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
