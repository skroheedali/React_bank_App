package com.alibank.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ApiLoanApplyRequest {

    @NotBlank(message = "customerId is required")
    private String customerId;

    @NotBlank(message = "loanType is required")
    private String loanType;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "1000.00", message = "amount must be at least 1000")
    private BigDecimal amount;

    @NotNull(message = "duration is required")
    private Integer duration;

    private String status;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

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

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
