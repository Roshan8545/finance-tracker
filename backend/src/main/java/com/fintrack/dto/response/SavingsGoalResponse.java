package com.fintrack.dto.response;

import com.fintrack.entity.enums.GoalStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class SavingsGoalResponse {

    private UUID id;
    private String name;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private BigDecimal remainingAmount;
    private BigDecimal percentageCompleted;
    private LocalDate targetDate;
    private GoalStatus status;
    private long daysRemaining;
    private int contributionCount;
    private Instant createdAt;
    private Instant updatedAt;

    public SavingsGoalResponse() {
    }

    public SavingsGoalResponse(UUID id, String name, BigDecimal targetAmount, BigDecimal currentAmount,
                               BigDecimal remainingAmount, BigDecimal percentageCompleted, LocalDate targetDate,
                               GoalStatus status, long daysRemaining, int contributionCount,
                               Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.remainingAmount = remainingAmount;
        this.percentageCompleted = percentageCompleted;
        this.targetDate = targetDate;
        this.status = status;
        this.daysRemaining = daysRemaining;
        this.contributionCount = contributionCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }

    public BigDecimal getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(BigDecimal currentAmount) { this.currentAmount = currentAmount; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public BigDecimal getPercentageCompleted() { return percentageCompleted; }
    public void setPercentageCompleted(BigDecimal percentageCompleted) { this.percentageCompleted = percentageCompleted; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public GoalStatus getStatus() { return status; }
    public void setStatus(GoalStatus status) { this.status = status; }

    public long getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; }

    public int getContributionCount() { return contributionCount; }
    public void setContributionCount(int contributionCount) { this.contributionCount = contributionCount; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private String name;
        private BigDecimal targetAmount;
        private BigDecimal currentAmount;
        private BigDecimal remainingAmount;
        private BigDecimal percentageCompleted;
        private LocalDate targetDate;
        private GoalStatus status;
        private long daysRemaining;
        private int contributionCount;
        private Instant createdAt;
        private Instant updatedAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder targetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; return this; }
        public Builder currentAmount(BigDecimal currentAmount) { this.currentAmount = currentAmount; return this; }
        public Builder remainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; return this; }
        public Builder percentageCompleted(BigDecimal percentageCompleted) { this.percentageCompleted = percentageCompleted; return this; }
        public Builder targetDate(LocalDate targetDate) { this.targetDate = targetDate; return this; }
        public Builder status(GoalStatus status) { this.status = status; return this; }
        public Builder daysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; return this; }
        public Builder contributionCount(int contributionCount) { this.contributionCount = contributionCount; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }

        public SavingsGoalResponse build() {
            return new SavingsGoalResponse(id, name, targetAmount, currentAmount, remainingAmount,
                    percentageCompleted, targetDate, status, daysRemaining, contributionCount, createdAt, updatedAt);
        }
    }
}
