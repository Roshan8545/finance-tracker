package com.fintrack.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class BudgetRequest {

    @NotNull(message = "Category ID is required")
    private UUID categoryId;

    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private int periodMonth;

    @Min(value = 2000, message = "Year must be valid")
    @Max(value = 2100, message = "Year must be valid")
    private int periodYear;

    @NotNull(message = "Budget amount is required")
    @DecimalMin(value = "0.01", message = "Budget amount must be greater than zero")
    private BigDecimal amount;

    @Min(value = 1, message = "Alert threshold must be between 1% and 100%")
    @Max(value = 100, message = "Alert threshold must be between 1% and 100%")
    private Integer alertThresholdPercentage = 80;

    public BudgetRequest() {
    }

    public BudgetRequest(UUID categoryId, int periodMonth, int periodYear, BigDecimal amount, Integer alertThresholdPercentage) {
        this.categoryId = categoryId;
        this.periodMonth = periodMonth;
        this.periodYear = periodYear;
        this.amount = amount;
        this.alertThresholdPercentage = alertThresholdPercentage;
    }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public int getPeriodMonth() { return periodMonth; }
    public void setPeriodMonth(int periodMonth) { this.periodMonth = periodMonth; }

    public int getPeriodYear() { return periodYear; }
    public void setPeriodYear(int periodYear) { this.periodYear = periodYear; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getAlertThresholdPercentage() { return alertThresholdPercentage; }
    public void setAlertThresholdPercentage(Integer alertThresholdPercentage) { this.alertThresholdPercentage = alertThresholdPercentage; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID categoryId;
        private int periodMonth;
        private int periodYear;
        private BigDecimal amount;
        private Integer alertThresholdPercentage = 80;

        public Builder categoryId(UUID categoryId) { this.categoryId = categoryId; return this; }
        public Builder periodMonth(int periodMonth) { this.periodMonth = periodMonth; return this; }
        public Builder periodYear(int periodYear) { this.periodYear = periodYear; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder alertThresholdPercentage(Integer alertThresholdPercentage) { this.alertThresholdPercentage = alertThresholdPercentage; return this; }

        public BudgetRequest build() {
            return new BudgetRequest(categoryId, periodMonth, periodYear, amount, alertThresholdPercentage);
        }
    }
}
