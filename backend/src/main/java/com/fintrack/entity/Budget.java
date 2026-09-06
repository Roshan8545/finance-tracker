package com.fintrack.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Monthly Category-wise Budget Entity (Pure Java)
 */
@Entity
@Table(name = "budgets",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_budget_user_cat_period", columnNames = {"user_id", "category_id", "period_month", "period_year"})
        },
        indexes = {
                @Index(name = "idx_budgets_user_period", columnList = "user_id, period_year, period_month")
        }
)
public class Budget extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "period_month", nullable = false)
    private int periodMonth;

    @Column(name = "period_year", nullable = false)
    private int periodYear;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "alert_threshold_percentage", nullable = false)
    private int alertThresholdPercentage = 80;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public Budget() {
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public int getPeriodMonth() { return periodMonth; }
    public void setPeriodMonth(int periodMonth) { this.periodMonth = periodMonth; }

    public int getPeriodYear() { return periodYear; }
    public void setPeriodYear(int periodYear) { this.periodYear = periodYear; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public int getAlertThresholdPercentage() { return alertThresholdPercentage; }
    public void setAlertThresholdPercentage(int alertThresholdPercentage) { this.alertThresholdPercentage = alertThresholdPercentage; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private User user;
        private Category category;
        private int periodMonth;
        private int periodYear;
        private BigDecimal amount;
        private int alertThresholdPercentage = 80;
        private boolean isActive = true;

        public Builder user(User user) { this.user = user; return this; }
        public Builder category(Category category) { this.category = category; return this; }
        public Builder periodMonth(int periodMonth) { this.periodMonth = periodMonth; return this; }
        public Builder periodYear(int periodYear) { this.periodYear = periodYear; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder alertThresholdPercentage(int alertThresholdPercentage) { this.alertThresholdPercentage = alertThresholdPercentage; return this; }
        public Builder isActive(boolean isActive) { this.isActive = isActive; return this; }

        public Budget build() {
            Budget budget = new Budget();
            budget.setUser(this.user);
            budget.setCategory(this.category);
            budget.setPeriodMonth(this.periodMonth);
            budget.setPeriodYear(this.periodYear);
            budget.setAmount(this.amount);
            budget.setAlertThresholdPercentage(this.alertThresholdPercentage);
            budget.setActive(this.isActive);
            return budget;
        }
    }
}
