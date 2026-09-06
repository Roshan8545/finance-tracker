package com.fintrack.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class BudgetResponse {

    private UUID id;
    private UUID categoryId;
    private String categoryName;
    private String categoryColor;
    private String categoryIcon;
    private int periodMonth;
    private int periodYear;
    private BigDecimal budgetAmount;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private BigDecimal percentageUsed;
    private int alertThresholdPercentage;
    private boolean isExceeded;
    private boolean isThresholdReached;
    private boolean isActive;
    private Instant createdAt;

    public BudgetResponse() {
    }

    public BudgetResponse(UUID id, UUID categoryId, String categoryName, String categoryColor, String categoryIcon,
                          int periodMonth, int periodYear, BigDecimal budgetAmount, BigDecimal spentAmount,
                          BigDecimal remainingAmount, BigDecimal percentageUsed, int alertThresholdPercentage,
                          boolean isExceeded, boolean isThresholdReached, boolean isActive, Instant createdAt) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryColor = categoryColor;
        this.categoryIcon = categoryIcon;
        this.periodMonth = periodMonth;
        this.periodYear = periodYear;
        this.budgetAmount = budgetAmount;
        this.spentAmount = spentAmount;
        this.remainingAmount = remainingAmount;
        this.percentageUsed = percentageUsed;
        this.alertThresholdPercentage = alertThresholdPercentage;
        this.isExceeded = isExceeded;
        this.isThresholdReached = isThresholdReached;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategoryColor() { return categoryColor; }
    public void setCategoryColor(String categoryColor) { this.categoryColor = categoryColor; }

    public String getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; }

    public int getPeriodMonth() { return periodMonth; }
    public void setPeriodMonth(int periodMonth) { this.periodMonth = periodMonth; }

    public int getPeriodYear() { return periodYear; }
    public void setPeriodYear(int periodYear) { this.periodYear = periodYear; }

    public BigDecimal getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(BigDecimal budgetAmount) { this.budgetAmount = budgetAmount; }

    public BigDecimal getSpentAmount() { return spentAmount; }
    public void setSpentAmount(BigDecimal spentAmount) { this.spentAmount = spentAmount; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public BigDecimal getPercentageUsed() { return percentageUsed; }
    public void setPercentageUsed(BigDecimal percentageUsed) { this.percentageUsed = percentageUsed; }

    public int getAlertThresholdPercentage() { return alertThresholdPercentage; }
    public void setAlertThresholdPercentage(int alertThresholdPercentage) { this.alertThresholdPercentage = alertThresholdPercentage; }

    public boolean isExceeded() { return isExceeded; }
    public void setExceeded(boolean exceeded) { isExceeded = exceeded; }

    public boolean isThresholdReached() { return isThresholdReached; }
    public void setThresholdReached(boolean thresholdReached) { isThresholdReached = thresholdReached; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID categoryId;
        private String categoryName;
        private String categoryColor;
        private String categoryIcon;
        private int periodMonth;
        private int periodYear;
        private BigDecimal budgetAmount;
        private BigDecimal spentAmount;
        private BigDecimal remainingAmount;
        private BigDecimal percentageUsed;
        private int alertThresholdPercentage;
        private boolean isExceeded;
        private boolean isThresholdReached;
        private boolean isActive;
        private Instant createdAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder categoryId(UUID categoryId) { this.categoryId = categoryId; return this; }
        public Builder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public Builder categoryColor(String categoryColor) { this.categoryColor = categoryColor; return this; }
        public Builder categoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; return this; }
        public Builder periodMonth(int periodMonth) { this.periodMonth = periodMonth; return this; }
        public Builder periodYear(int periodYear) { this.periodYear = periodYear; return this; }
        public Builder budgetAmount(BigDecimal budgetAmount) { this.budgetAmount = budgetAmount; return this; }
        public Builder spentAmount(BigDecimal spentAmount) { this.spentAmount = spentAmount; return this; }
        public Builder remainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; return this; }
        public Builder percentageUsed(BigDecimal percentageUsed) { this.percentageUsed = percentageUsed; return this; }
        public Builder alertThresholdPercentage(int alertThresholdPercentage) { this.alertThresholdPercentage = alertThresholdPercentage; return this; }
        public Builder isExceeded(boolean isExceeded) { this.isExceeded = isExceeded; return this; }
        public Builder isThresholdReached(boolean isThresholdReached) { this.isThresholdReached = isThresholdReached; return this; }
        public Builder isActive(boolean isActive) { this.isActive = isActive; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public BudgetResponse build() {
            return new BudgetResponse(id, categoryId, categoryName, categoryColor, categoryIcon,
                    periodMonth, periodYear, budgetAmount, spentAmount, remainingAmount, percentageUsed,
                    alertThresholdPercentage, isExceeded, isThresholdReached, isActive, createdAt);
        }
    }
}
